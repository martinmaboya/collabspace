import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { documentApi } from '../services/api';
import Editor from '../components/Editor';
import type { Document, ShareRequest } from '../types';

const DocumentEditor: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [document, setDocument] = useState<Document | null>(null);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [showShareModal, setShowShareModal] = useState(false);
  const [shareEmail, setShareEmail] = useState('');
  const [sharePermission, setSharePermission] = useState<'READ' | 'WRITE'>('WRITE');

  useEffect(() => {
    if (id) {
      loadDocument();
    }
  }, [id]);

  const loadDocument = async () => {
    try {
      const doc = await documentApi.getById(Number(id));
      setDocument(doc);
      setTitle(doc.title);
      setContent(doc.content);
    } catch (error) {
      console.error('Error loading document:', error);
      alert('Failed to load document');
      navigate('/');
    } finally {
      setLoading(false);
    }
  };

  const handleSave = useCallback(async () => {
    if (!id || saving) return;
    
    setSaving(true);
    try {
      await documentApi.update(Number(id), { title, content });
    } catch (error) {
      console.error('Error saving document:', error);
    } finally {
      setSaving(false);
    }
  }, [id, title, content, saving]);

  useEffect(() => {
    const timer = setTimeout(() => {
      if (document && (title !== document.title || content !== document.content)) {
        handleSave();
      }
    }, 1000);

    return () => clearTimeout(timer);
  }, [title, content, document, handleSave]);

  const handleShare = async () => {
    if (!shareEmail.trim() || !id) return;
    
    try {
      const request: ShareRequest = {
        userEmail: shareEmail,
        permission: sharePermission,
      };
      await documentApi.share(Number(id), request);
      setShareEmail('');
      setShowShareModal(false);
      await loadDocument();
    } catch (error: any) {
      alert(error.response?.data?.message || 'Error sharing document');
    }
  };

  const handleRemoveShare = async (userId: number) => {
    if (!id || !confirm('Remove this share?')) return;
    
    try {
      await documentApi.removeShare(Number(id), userId);
      await loadDocument();
    } catch (error) {
      console.error('Error removing share:', error);
    }
  };

  if (loading) {
    return <div className="flex items-center justify-center min-h-screen">Loading...</div>;
  }

  if (!document) {
    return <div className="flex items-center justify-center min-h-screen">Document not found</div>;
  }

  return (
    <div className="min-h-screen bg-gray-100">
      <nav className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 py-3 flex items-center justify-between">
          <div className="flex items-center gap-4">
            <button
              onClick={() => navigate('/')}
              className="text-gray-600 hover:text-gray-800"
            >
              ← Back
            </button>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="text-xl font-semibold border-b-2 border-transparent hover:border-gray-300 focus:border-blue-500 outline-none px-2 py-1"
              placeholder="Untitled Document"
            />
          </div>
          <div className="flex items-center gap-3">
            {saving && <span className="text-sm text-gray-500">Saving...</span>}
            {!saving && <span className="text-sm text-green-600">✓ Saved</span>}
            {document.isOwner && (
              <button
                onClick={() => setShowShareModal(true)}
                className="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600"
              >
                Share
              </button>
            )}
          </div>
        </div>
      </nav>

      <div className="max-w-5xl mx-auto px-4 py-6">
        <div className="bg-white rounded-lg shadow-lg p-6 mb-6">
          <Editor
            content={content}
            onUpdate={setContent}
            editable={document.isOwner || document.shares.some(s => s.permission === 'WRITE')}
          />
        </div>

        {document.shares.length > 0 && (
          <div className="bg-white rounded-lg shadow p-4">
            <h3 className="font-semibold mb-3">Shared with:</h3>
            <div className="space-y-2">
              {document.shares.map(share => (
                <div key={share.userId} className="flex items-center justify-between p-2 bg-gray-50 rounded">
                  <div>
                    <div className="font-medium">{share.userName}</div>
                    <div className="text-sm text-gray-600">{share.userEmail}</div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="text-sm px-2 py-1 bg-gray-200 rounded">
                      {share.permission}
                    </span>
                    {document.isOwner && (
                      <button
                        onClick={() => handleRemoveShare(share.userId)}
                        className="text-red-500 hover:text-red-700"
                      >
                        Remove
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>

      {showShareModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-lg p-6 max-w-md w-full">
            <h2 className="text-xl font-bold mb-4">Share Document</h2>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium mb-1">User Email</label>
                <input
                  type="email"
                  value={shareEmail}
                  onChange={(e) => setShareEmail(e.target.value)}
                  className="w-full px-3 py-2 border rounded-lg"
                  placeholder="user@example.com"
                />
              </div>
              <div>
                <label className="block text-sm font-medium mb-1">Permission</label>
                <select
                  value={sharePermission}
                  onChange={(e) => setSharePermission(e.target.value as 'READ' | 'WRITE')}
                  className="w-full px-3 py-2 border rounded-lg"
                >
                  <option value="READ">Read Only</option>
                  <option value="WRITE">Read & Write</option>
                </select>
              </div>
              <div className="flex gap-2">
                <button
                  onClick={handleShare}
                  className="flex-1 px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600"
                >
                  Share
                </button>
                <button
                  onClick={() => {
                    setShowShareModal(false);
                    setShareEmail('');
                  }}
                  className="flex-1 px-4 py-2 bg-gray-200 rounded hover:bg-gray-300"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default DocumentEditor;
