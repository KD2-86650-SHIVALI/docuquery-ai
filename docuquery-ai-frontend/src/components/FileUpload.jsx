import { useState, useCallback } from 'react'
import { useDropzone } from 'react-dropzone'
import axios from 'axios'

const API_URL = 'http://localhost:8080/api/documents'

function FileUpload({ onUploadSuccess }) {
  const [uploading, setUploading] = useState(false)
  const [message, setMessage] = useState('')

  const onDrop = useCallback(async (acceptedFiles) => {
    const file = acceptedFiles[0]
    if (!file) return

    const formData = new FormData()
    formData.append('file', file)

    setUploading(true)
    setMessage('')

    try {
      const response = await axios.post(`${API_URL}/upload`, formData)
      setMessage(`✅ ${response.data.fileName} uploaded successfully!`)
      onUploadSuccess(response.data)
    } catch (error) {
      setMessage('❌ Upload failed. Try again.')
    } finally {
      setUploading(false)
    }
  }, [onUploadSuccess])

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: {
      'text/csv': ['.csv'],
      'text/plain': ['.txt'],
      'application/json': ['.json'],
      'application/pdf': ['.pdf']
    },
    maxFiles: 1
  })

  return (
    <div className="upload-section">
      <h3>Upload Document</h3>
      <div {...getRootProps()} className={`dropzone ${isDragActive ? 'active' : ''}`}>
        <input {...getInputProps()} />
        {uploading ? (
          <p>⏳ Uploading...</p>
        ) : isDragActive ? (
          <p>📥 Drop the file here</p>
        ) : (
          <p>📁 Drag & drop a file here, or click to select<br/>
            <small>Supports: CSV, TXT, JSON, PDF</small>
          </p>
        )}
      </div>
      {message && <p className="upload-message">{message}</p>}
    </div>
  )
}

export default FileUpload