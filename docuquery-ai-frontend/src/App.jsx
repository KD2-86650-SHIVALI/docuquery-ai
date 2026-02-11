import { useState } from 'react'
import FileUpload from './components/FileUpload'
import ChatWindow from './components/ChatWindow'
import DocumentList from './components/DocumentList'

function App() {
  const [selectedDoc, setSelectedDoc] = useState(null)
  const [refreshDocs, setRefreshDocs] = useState(0)

  const handleUploadSuccess = (data) => {
    setSelectedDoc(data.documentId)
    setRefreshDocs(prev => prev + 1)
  }

  return (
    <div className="app">
      <header className="header">
        <h1>📄 DocuQuery AI</h1>
        <p>Upload a document and ask questions about it</p>
      </header>

      <div className="main-content">
        <div className="sidebar">
          <FileUpload onUploadSuccess={handleUploadSuccess} />
          <DocumentList
            onSelectDoc={setSelectedDoc}
            selectedDoc={selectedDoc}
            refresh={refreshDocs}
          />
        </div>

        <div className="chat-section">
          {selectedDoc ? (
            <ChatWindow documentId={selectedDoc} />
          ) : (
            <div className="no-doc">
              <h2>👈 Upload a file or select a document to start</h2>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default App