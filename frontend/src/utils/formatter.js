export const clientTimezone = Intl.DateTimeFormat().resolvedOptions().timeZone

export const formatDateTime = (d) => {
  // const date = new Date(typeof d === 'string' ? `${d.replace(' ', 'T')}Z` : d);
  const date = new Date(d)
  return date.toLocaleString('en-GB', {
    timeZone: clientTimezone
  })
}

export const formatFileSize = (sizeInBytes) => {
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let size = sizeInBytes
  let unitIndex = 0

  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }

  return `${size.toFixed(2)} ${units[unitIndex]}`
}
