import { useState, useEffect } from 'react'
import axios from 'axios'

const API_URL = 'http://localhost:8080/api/documents'

function DocumentList({ onSelectDoc, selectedDoc, refresh }) {
  const [docs, setDocs] = useState([])

  useEffect(() => {
    loadDocs()
  }, [refresh])

  const loadDocs = async () => {
    try {
      const response = await axios.get(`${API_URL}/all`)
      setDocs(response.data)
    } catch (error) {
      console.error('Failed to load documents')
    }
  }

  return (
    <div className="doc-list">
      <h3>📚 Your Documents</h3>
      {docs.length === 0 ? (
        <p className="no-docs">No documents uploaded yet</p>
      ) : (
        docs.map(doc => (
          <div
            key={doc.id}
            className={`doc-item ${selectedDoc === doc.id ? 'active' : ''}`}
            onClick={() => onSelectDoc(doc.id)}
          >
            <span className="doc-icon">
              {doc.fileType === 'csv' ? '📊' :
               doc.fileType === 'pdf' ? '📕' :
               doc.fileType === 'json' ? '📋' : '📄'}
            </span>
            <div className="doc-info">
              <strong>{doc.fileName}</strong>
              <small>{doc.totalChunks} chunks • {doc.fileType.toUpperCase()}</small>
            </div>
          </div>
        ))
      )}
    </div>
  )
}

export default DocumentList