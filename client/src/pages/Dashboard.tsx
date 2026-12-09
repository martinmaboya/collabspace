import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { documentApi } from '../services/api';
import type { Document } from '../types';

const Dashboard: React.FC = () => {
  const [documents, setDocuments] = useState<Document[]>([]);
  const [loading, setLoading] = useState(true);
  const [showNewDoc, setShowNewDoc] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [uploadFile, setUploadFile] = useState<File | null>(null);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    loadDocuments();
  }, []);

  const loadDocuments = async () => {
    try {
      const docs = await documentApi.getAll();
      setDocuments(docs);
    } catch (error) {
      console.error('Error loading documents:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateDoc = async () => {
    if (!newTitle.trim()) return;
    
    try {
      const doc = await documentApi.create({ title: newTitle, content: '' });
      navigate(`/document/${doc.id}`);
    } catch (error) {
      console.error('Error creating document:', error);
    }
  };

  const handleFileUpload = async () => {
    if (!uploadFile) return;
    
    try {
      const doc = await documentApi.upload(uploadFile);
      navigate(`/document/${doc.id}`);
    } catch (error: any) {
      alert(error.response?.data?.message || 'Error uploading file');
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this document?')) return;
    
    try {
      await documentApi.delete(id);
      setDocuments(documents.filter(doc => doc.id !== id));
    } catch (error) {
      console.error('Error deleting document:', error);
    }
  };

  const ownedDocs = documents.filter(doc => doc.isOwner);
  const sharedDocs = documents.filter(doc => !doc.isOwner);

  return (
    <div className="min-h-screen bg-gray-100">
      <nav className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
          <h1 className="text-2xl font-bold text-blue-600">CollabDocs</h1>
          <div className="flex items-center gap-4">
            <span className="text-gray-600">Hello, {user?.name}</span>
            <button
              onClick={logout}
              className="px-4 py-2 text-gray-600 hover:text-gray-800"
            >
              Logout
            </button>
          </div>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 py-8">
        <div className="mb-6 flex gap-4">
          <button
            onClick={() => setShowNewDoc(!showNewDoc)}
            className="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600"
          >
            + New Document
          </button>
          <label className="px-4 py-2 bg-green-500 text-white rounded-lg hover:bg-green-600 cursor-pointer">
            📁 Upload File
            <input
              type="file"
              accept=".txt,.md,.docx"
              onChange={async (e) => {
                const file = e.target.files?.[0];
                if (file) {
                  try {
                    const doc = await documentApi.upload(file);
                    navigate(`/document/${doc.id}`);
                  } catch (error: any) {
                    alert(error.response?.data?.message || 'Error uploading file');
                  }
                }
              }}
              className="hidden"
            />
          </label>
        </div>

        {showNewDoc && (
          <div className="bg-white rounded-lg shadow p-4 mb-6">
            <input
              type="text"
              placeholder="Document title..."
              value={newTitle}
              onChange={(e) => setNewTitle(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleCreateDoc()}
              className="w-full px-3 py-2 border rounded-lg mb-2"
              autoFocus
            />
            <div className="flex gap-2">
              <button
                onClick={handleCreateDoc}
                className="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600"
              >
                Create
              </button>
              <button
                onClick={() => {
                  setShowNewDoc(false);
                  setNewTitle('');
                }}
                className="px-4 py-2 bg-gray-200 rounded hover:bg-gray-300"
              >
                Cancel
              </button>
            </div>
          </div>
        )}

        {loading ? (
          <div className="text-center py-12">Loading...</div>
        ) : (
          <>
            <section className="mb-8">
              <h2 className="text-xl font-bold mb-4">My Documents ({ownedDocs.length})</h2>
              {ownedDocs.length === 0 ? (
                <p className="text-gray-500">No documents yet. Create one to get started!</p>
              ) : (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {ownedDocs.map(doc => (
                    <div key={doc.id} className="bg-white rounded-lg shadow p-4 hover:shadow-lg transition">
                      <h3
                        className="font-semibold mb-2 cursor-pointer hover:text-blue-600"
                        onClick={() => navigate(`/document/${doc.id}`)}
                      >
                        {doc.title}
                      </h3>
                      <p className="text-sm text-gray-600 mb-2">
                        Updated: {new Date(doc.updatedAt).toLocaleDateString()}
                      </p>
                      <p className="text-xs text-gray-500 mb-3">
                        Shared with {doc.shares.length} user(s)
                      </p>
                      <div className="flex gap-2">
                        <button
                          onClick={() => navigate(`/document/${doc.id}`)}
                          className="flex-1 px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 text-sm"
                        >
                          Open
                        </button>
                        <button
                          onClick={() => handleDelete(doc.id)}
                          className="px-3 py-1 bg-red-500 text-white rounded hover:bg-red-600 text-sm"
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </section>

            <section>
              <h2 className="text-xl font-bold mb-4">Shared with Me ({sharedDocs.length})</h2>
              {sharedDocs.length === 0 ? (
                <p className="text-gray-500">No shared documents yet.</p>
              ) : (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {sharedDocs.map(doc => (
                    <div key={doc.id} className="bg-white rounded-lg shadow p-4 hover:shadow-lg transition">
                      <h3
                        className="font-semibold mb-2 cursor-pointer hover:text-blue-600"
                        onClick={() => navigate(`/document/${doc.id}`)}
                      >
                        {doc.title}
                      </h3>
                      <p className="text-sm text-gray-600 mb-2">
                        Owner: {doc.ownerName}
                      </p>
                      <p className="text-xs text-gray-500 mb-3">
                        Updated: {new Date(doc.updatedAt).toLocaleDateString()}
                      </p>
                      <button
                        onClick={() => navigate(`/document/${doc.id}`)}
                        className="w-full px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 text-sm"
                      >
                        Open
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </section>
          </>
        )}
      </div>
    </div>
  );
};

export default Dashboard;
