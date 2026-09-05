import html2canvas from 'html2canvas'
import { jsPDF } from 'jspdf'

/** Renders the visible timetable surface into a downloadable, paginated PDF. */
export async function exportTimetablePdf(element, filename) {
  const canvas = await html2canvas(element, {
    backgroundColor: '#ffffff',
    scale: 2,
    useCORS: true,
    windowWidth: element.scrollWidth,
    windowHeight: element.scrollHeight
  })

  const pdf = new jsPDF({ orientation: 'landscape', unit: 'mm', format: 'a4', compress: true })
  const margin = 8
  const pageWidth = pdf.internal.pageSize.getWidth() - margin * 2
  const pageHeight = pdf.internal.pageSize.getHeight() - margin * 2
  const sourcePageHeight = Math.floor((pageHeight * canvas.width) / pageWidth)

  for (let sourceY = 0; sourceY < canvas.height; sourceY += sourcePageHeight) {
    const sliceHeight = Math.min(sourcePageHeight, canvas.height - sourceY)
    const slice = document.createElement('canvas')
    slice.width = canvas.width
    slice.height = sliceHeight
    const context = slice.getContext('2d')
    context.fillStyle = '#ffffff'
    context.fillRect(0, 0, slice.width, slice.height)
    context.drawImage(canvas, 0, sourceY, canvas.width, sliceHeight, 0, 0, canvas.width, sliceHeight)

    const renderedHeight = (sliceHeight * pageWidth) / canvas.width
    if (sourceY > 0) pdf.addPage()
    pdf.addImage(slice, 'PNG', margin, margin, pageWidth, renderedHeight, undefined, 'FAST')
  }

  pdf.save(filename)
}
