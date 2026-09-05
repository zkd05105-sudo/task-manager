import request from './request'

function formData(file, className) {
  const data = new FormData()
  data.append('file', file)
  if (className) data.append('className', className)
  return data
}

export function previewTimetable(file, className) {
  return request.post('/timetables/preview', formData(file, className), {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function importTimetable(file, className) {
  return request.post('/timetables/import', formData(file, className), {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getTimetable(params) {
  return request.get('/timetables', { params })
}
