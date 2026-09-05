package com.taskmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanager.common.BusinessException;
import com.taskmanager.dto.TimetableEntryVO;
import com.taskmanager.dto.TimetablePreviewVO;
import com.taskmanager.dto.TimetableSummaryVO;
import com.taskmanager.dto.TimetableViewVO;
import com.taskmanager.entity.TimetableEntry;
import com.taskmanager.entity.TimetableImport;
import com.taskmanager.entity.User;
import com.taskmanager.mapper.TimetableEntryMapper;
import com.taskmanager.mapper.TimetableImportMapper;
import com.taskmanager.mapper.UserMapper;
import com.taskmanager.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Imports the school's common timetable layout while keeping every record scoped
 * to the currently authenticated user.
 */
@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private static final Pattern TERM_PATTERN = Pattern.compile("(\\d{4}-\\d{4}学年第?\\d学期)");
    private static final Pattern WEEK_PATTERN = Pattern.compile("(\\d{1,2})\\s*-\\s*(\\d{1,2})\\s*周");
    private static final Pattern PERIOD_PATTERN = Pattern.compile("(\\d{1,2})\\s*-\\s*(\\d{1,2})\\s*节");
    private static final Pattern CLASSROOM_PATTERN = Pattern.compile("地点\\s*[:：]\\s*(.*?)(?=\\s*(?:周数|教师)\\s*[:：]|$)");
    private static final Pattern TEACHER_PATTERN = Pattern.compile("教师\\s*[:：]\\s*(.+)$");

    private final TimetableImportMapper timetableImportMapper;
    private final TimetableEntryMapper timetableEntryMapper;
    private final UserMapper userMapper;

    @Override
    public TimetablePreviewVO preview(MultipartFile file, String className) {
        User user = getCurrentUser();
        ParsedTimetable parsed = parse(file, className);
        TimetableImport existing = parsed.className == null ? null
                : findImport(user.getId(), parsed.term, parsed.className);
        int existingEntryCount = existing == null ? 0 : countEntries(existing.getId());

        return TimetablePreviewVO.builder()
                .term(parsed.term)
                .className(parsed.className)
                .availableClasses(parsed.availableClasses)
                .entries(toEntryVOs(parsed.entries))
                .specialNotes(parsed.specialNotes)
                .replaceExisting(existing != null)
                .existingEntryCount(existingEntryCount)
                .build();
    }

    @Override
    @Transactional
    public TimetableViewVO importTimetable(MultipartFile file, String className) {
        User user = getCurrentUser();
        ParsedTimetable parsed = parse(file, className);
        if (parsed.className == null) {
            throw new BusinessException("请选择要导入的班级课表");
        }
        if (parsed.entries.isEmpty()) {
            throw new BusinessException("未解析到课程，请确认选择了正确的班级列");
        }

        TimetableImport existing = findImport(user.getId(), parsed.term, parsed.className);
        if (existing != null) {
            timetableEntryMapper.delete(new LambdaQueryWrapper<TimetableEntry>()
                    .eq(TimetableEntry::getImportId, existing.getId()));
            timetableImportMapper.deleteById(existing.getId());
        }

        TimetableImport imported = new TimetableImport();
        imported.setOwnerId(user.getId());
        imported.setTerm(parsed.term);
        imported.setClassName(parsed.className);
        imported.setSourceFileName(file.getOriginalFilename());
        imported.setSpecialNotes(parsed.specialNotes);
        timetableImportMapper.insert(imported);

        for (TimetableEntry entry : parsed.entries) {
            entry.setImportId(imported.getId());
            timetableEntryMapper.insert(entry);
        }

        return buildView(user.getId(), imported, null);
    }

    @Override
    public TimetableViewVO getTimetable(Long importId, Integer week) {
        User user = getCurrentUser();
        TimetableImport selected;
        if (importId != null) {
            selected = timetableImportMapper.selectOne(new LambdaQueryWrapper<TimetableImport>()
                    .eq(TimetableImport::getId, importId)
                    .eq(TimetableImport::getOwnerId, user.getId()));
            if (selected == null) {
                throw new BusinessException(404, "课表不存在或不属于当前用户");
            }
        } else {
            selected = timetableImportMapper.selectOne(new LambdaQueryWrapper<TimetableImport>()
                    .eq(TimetableImport::getOwnerId, user.getId())
                    .orderByDesc(TimetableImport::getUpdatedAt)
                    .last("LIMIT 1"));
        }
        return buildView(user.getId(), selected, week);
    }

    private TimetableViewVO buildView(Long ownerId, TimetableImport selected, Integer week) {
        List<TimetableSummaryVO> summaries = listSummaries(ownerId);
        if (selected == null) {
            return TimetableViewVO.builder()
                    .week(week)
                    .entries(List.of())
                    .schedules(summaries)
                    .build();
        }

        List<TimetableEntry> entries = timetableEntryMapper.selectList(new LambdaQueryWrapper<TimetableEntry>()
                .eq(TimetableEntry::getImportId, selected.getId())
                .orderByAsc(TimetableEntry::getWeekday)
                .orderByAsc(TimetableEntry::getStartPeriod));
        if (week != null) {
            if (week < 1 || week > 30) {
                throw new BusinessException("周次应在 1 到 30 之间");
            }
            entries = entries.stream().filter(entry -> occursInWeek(entry, week)).toList();
        }

        return TimetableViewVO.builder()
                .importId(selected.getId())
                .term(selected.getTerm())
                .className(selected.getClassName())
                .week(week)
                .entries(toEntryVOs(entries))
                .specialNotes(selected.getSpecialNotes())
                .schedules(summaries)
                .build();
    }

    private List<TimetableSummaryVO> listSummaries(Long ownerId) {
        return timetableImportMapper.selectList(new LambdaQueryWrapper<TimetableImport>()
                        .eq(TimetableImport::getOwnerId, ownerId)
                        .orderByDesc(TimetableImport::getUpdatedAt))
                .stream()
                .map(item -> TimetableSummaryVO.builder()
                        .id(item.getId())
                        .term(item.getTerm())
                        .className(item.getClassName())
                        .entryCount(countEntries(item.getId()))
                        .build())
                .toList();
    }

    private boolean occursInWeek(TimetableEntry entry, int week) {
        if (entry.getStartWeek() != null && week < entry.getStartWeek()) return false;
        if (entry.getEndWeek() != null && week > entry.getEndWeek()) return false;
        return switch (entry.getWeekPattern()) {
            case "ODD" -> week % 2 == 1;
            case "EVEN" -> week % 2 == 0;
            default -> true;
        };
    }

    private TimetableImport findImport(Long ownerId, String term, String className) {
        return timetableImportMapper.selectOne(new LambdaQueryWrapper<TimetableImport>()
                .eq(TimetableImport::getOwnerId, ownerId)
                .eq(TimetableImport::getTerm, term)
                .eq(TimetableImport::getClassName, className));
    }

    private int countEntries(Long importId) {
        return Math.toIntExact(timetableEntryMapper.selectCount(new LambdaQueryWrapper<TimetableEntry>()
                .eq(TimetableEntry::getImportId, importId)));
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException(401, "未登录");
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, auth.getName()));
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return user;
    }

    private ParsedTimetable parse(MultipartFile file, String requestedClass) {
        validateFile(file);
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new BusinessException("课表文件不包含工作表");
            }
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter(Locale.SIMPLIFIED_CHINESE);
            int headerRow = findHeaderRow(sheet, formatter);
            if (headerRow < 0) {
                throw new BusinessException("未识别到班级课表表头，请上传学校总课表 XLS 或 XLSX 文件");
            }

            List<ClassColumn> classes = findClassColumns(sheet.getRow(headerRow), formatter);
            if (classes.isEmpty()) {
                throw new BusinessException("课表中没有可选择的班级列");
            }
            List<String> classNames = classes.stream().map(ClassColumn::name).toList();
            String term = findTerm(sheet, headerRow, formatter);
            if (requestedClass == null || requestedClass.isBlank()) {
                return new ParsedTimetable(term, null, classNames, List.of(), null);
            }

            ClassColumn selected = classes.stream()
                    .filter(item -> item.name.equals(requestedClass.trim()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("所选班级不在该课表文件中"));

            List<TimetableEntry> entries = new ArrayList<>();
            StringBuilder specialNotes = new StringBuilder();
            Integer currentWeekday = null;
            for (int rowIndex = headerRow + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                String firstCell = cellText(row, 0, formatter);
                String periodCell = cellText(row, 1, formatter);
                String courseCell = cellText(row, selected.column, formatter);

                if (firstCell.contains("星期")) {
                    currentWeekday = weekday(firstCell);
                }
                if (firstCell.contains("备注")) {
                    appendNote(specialNotes, courseCell);
                    continue;
                }
                if (currentWeekday == null || courseCell.isBlank() || periodCell.isBlank()) continue;

                TimetableEntry entry = parseEntry(courseCell, currentWeekday, periodCell);
                if (entry != null) entries.add(entry);
            }
            entries.sort(Comparator.comparing(TimetableEntry::getWeekday)
                    .thenComparing(TimetableEntry::getStartPeriod));
            return new ParsedTimetable(term, selected.name, classNames, entries,
                    specialNotes.isEmpty() ? null : specialNotes.toString());
        } catch (BusinessException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw new BusinessException("课表解析失败，请确认文件未损坏且格式为 XLS 或 XLSX");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择课表文件");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(Locale.ROOT).matches(".*\\.(xls|xlsx)$")) {
            throw new BusinessException("仅支持 .xls 或 .xlsx 课表文件");
        }
    }

    private int findHeaderRow(Sheet sheet, DataFormatter formatter) {
        int last = Math.min(sheet.getLastRowNum(), 20);
        for (int rowIndex = 0; rowIndex <= last; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            boolean hasPeriodHeader = false;
            long classLikeCells = 0;
            for (int column = 0; column < row.getLastCellNum(); column++) {
                String value = cellText(row, column, formatter);
                if ("节次".equals(value)) hasPeriodHeader = true;
                if (column >= 2 && !value.isBlank()) classLikeCells++;
            }
            if (hasPeriodHeader && classLikeCells >= 2) return rowIndex;
        }
        return -1;
    }

    private List<ClassColumn> findClassColumns(Row header, DataFormatter formatter) {
        List<ClassColumn> result = new ArrayList<>();
        for (int column = 0; column < header.getLastCellNum(); column++) {
            String value = cellText(header, column, formatter);
            if (column >= 2 && !value.isBlank()) result.add(new ClassColumn(column, value));
        }
        return result;
    }

    private String findTerm(Sheet sheet, int headerRow, DataFormatter formatter) {
        for (int rowIndex = 0; rowIndex < headerRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            for (int column = 0; column < row.getLastCellNum(); column++) {
                Matcher matcher = TERM_PATTERN.matcher(cellText(row, column, formatter));
                if (matcher.find()) return matcher.group(1);
            }
        }
        return "未标注学期";
    }

    private TimetableEntry parseEntry(String source, int weekday, String periodCell) {
        String text = source.replace('\r', '\n').replace("★", " ").trim();
        List<String> lines = text.lines().map(String::trim).filter(line -> !line.isBlank()).toList();
        if (lines.isEmpty()) return null;

        int[] periods = matchRange(PERIOD_PATTERN, text);
        if (periods == null) periods = parseRange(periodCell);
        if (periods == null) return null;

        int[] weeks = matchRange(WEEK_PATTERN, text);
        String compact = text.replaceAll("\\s+", "");
        String weekPattern = compact.contains("双") ? "EVEN" : compact.contains("单") ? "ODD" : "ALL";

        String title = lines.get(0)
                .replaceAll("\\s*(地点|周数|教师)\\s*[:：].*$", "")
                .trim();
        if (title.isBlank()) return null;

        TimetableEntry entry = new TimetableEntry();
        entry.setCourseName(title);
        entry.setWeekday(weekday);
        entry.setStartPeriod(periods[0]);
        entry.setEndPeriod(periods[1]);
        if (weeks != null) {
            entry.setStartWeek(weeks[0]);
            entry.setEndWeek(weeks[1]);
        }
        entry.setWeekPattern(weekPattern);
        entry.setClassroom(matchValue(CLASSROOM_PATTERN, text));

        String teacher = matchValue(TEACHER_PATTERN, text);
        if (teacher == null && lines.size() >= 3) {
            String lastLine = lines.get(lines.size() - 1);
            if (!lastLine.contains("周") && !lastLine.contains("节") && !lastLine.contains("地点")) {
                teacher = lastLine;
            }
        }
        entry.setTeacher(teacher);
        entry.setRawText(text);
        return entry;
    }

    private int[] matchRange(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        if (!matcher.find()) return null;
        return new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))};
    }

    private int[] parseRange(String value) {
        Matcher matcher = Pattern.compile("(\\d{1,2})\\s*-\\s*(\\d{1,2})").matcher(value);
        if (!matcher.find()) return null;
        return new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))};
    }

    private String matchValue(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    private int weekday(String value) {
        if (value.contains("一")) return 1;
        if (value.contains("二")) return 2;
        if (value.contains("三")) return 3;
        if (value.contains("四")) return 4;
        if (value.contains("五")) return 5;
        if (value.contains("六")) return 6;
        if (value.contains("日") || value.contains("天")) return 7;
        throw new BusinessException("无法识别课表中的星期信息: " + value);
    }

    private void appendNote(StringBuilder notes, String value) {
        String cleaned = value.replace('\r', '\n').trim();
        if (cleaned.isBlank()) return;
        if (!notes.isEmpty()) notes.append("\n\n");
        notes.append(cleaned);
    }

    private String cellText(Row row, int column, DataFormatter formatter) {
        Cell cell = row.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private List<TimetableEntryVO> toEntryVOs(List<TimetableEntry> entries) {
        return entries.stream().map(entry -> TimetableEntryVO.builder()
                .id(entry.getId())
                .courseName(entry.getCourseName())
                .teacher(entry.getTeacher())
                .classroom(entry.getClassroom())
                .weekday(entry.getWeekday())
                .startPeriod(entry.getStartPeriod())
                .endPeriod(entry.getEndPeriod())
                .startWeek(entry.getStartWeek())
                .endWeek(entry.getEndWeek())
                .weekPattern(entry.getWeekPattern())
                .rawText(entry.getRawText())
                .build()).toList();
    }

    private record ClassColumn(int column, String name) {
    }

    private record ParsedTimetable(String term, String className, List<String> availableClasses,
                                   List<TimetableEntry> entries, String specialNotes) {
    }
}
