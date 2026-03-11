import React, { useState, useEffect, useRef } from 'react';
import {
  SparklesIcon,
  PaperAirplaneIcon,
  DocumentArrowUpIcon,
  DocumentTextIcon,
  CheckCircleIcon,
  PlusIcon,
  BookOpenIcon,
  AcademicCapIcon,
  CheckBadgeIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';
import aiService from '../../services/aiService';
import questionService from '../../services/questionService';
import subjectService from '../../services/subjectService';
import toast from 'react-hot-toast';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

const AIAssistant = () => {
  const [activeTab, setActiveTab] = useState('generate');
  const [loading, setLoading] = useState(false);
  const [aiStatus, setAiStatus] = useState({ configured: false, checking: true });
  const [aiProvider, setAiProvider] = useState(''); // "gemini" or "openai"
  const fileInputRef = useRef(null);

  // Subjects and Topics
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [selectedSubjectId, setSelectedSubjectId] = useState('');
  const [selectedTopicId, setSelectedTopicId] = useState('');

  // Generate Questions State
  const [topic, setTopic] = useState('');
  const [difficulty, setDifficulty] = useState('EASY');
  const [cognitiveLevel, setCognitiveLevel] = useState('REMEMBER');
  const [questionType, setQuestionType] = useState('MULTIPLE_CHOICE');
  const [questionCount, setQuestionCount] = useState(5);
  const [grade, setGrade] = useState('1'); // Default grade
  const [generatedQuestions, setGeneratedQuestions] = useState([]);
  const [savingQuestions, setSavingQuestions] = useState(false);

  // Helper to handle number input
  const handleQuestionCountChange = (e) => {
    const value = parseInt(e.target.value);
    setQuestionCount(isNaN(value) ? 5 : Math.min(Math.max(value, 1), 20));
  };

  // Document Upload State
  const [uploadedDocument, setUploadedDocument] = useState(null);
  const [documentContent, setDocumentContent] = useState('');
  const [documentLoading, setDocumentLoading] = useState(false);

  // Chat State
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      content: 'Xin chào! Tôi là trợ lý AI của bạn. Tôi có thể giúp bạn tạo câu hỏi, phân tích học sinh, và hỗ trợ giảng dạy. Bạn cần giúp gì?',
    },
  ]);
  const [inputMessage, setInputMessage] = useState('');

  useEffect(() => {
    fetchSubjects();
    checkAIStatus();
  }, []);

  useEffect(() => {
    if (selectedSubjectId) {
      // Fetch topics for the selected subject from API
      const fetchTopics = async () => {
        try {
          const topicsData = await subjectService.getSubjectTopics(selectedSubjectId);
          setTopics(Array.isArray(topicsData) ? topicsData : []);
        } catch (error) {
          console.error('Error fetching topics:', error);
          setTopics([]);
        }
      };
      fetchTopics();
      setSelectedTopicId('');
    } else {
      setTopics([]);
    }
  }, [selectedSubjectId]);

  // When topic is selected from dropdown, update the topic text field
  useEffect(() => {
    if (selectedTopicId) {
      const selectedTopic = topics.find((t) => t.id === parseInt(selectedTopicId));
      if (selectedTopic) {
        setTopic(selectedTopic.name);
      }
    }
  }, [selectedTopicId, topics]);

  const checkAIStatus = async () => {
    try {
      const status = await aiService.checkStatus();
      setAiStatus({ ...status, checking: false });
      // Luôn dùng Gemini
      setAiProvider('gemini');
    } catch (error) {
      setAiStatus({ configured: false, checking: false });
    }
  };

  const fetchSubjects = async () => {
    try {
      const data = await subjectService.getAllSubjects();
      setSubjects(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error fetching subjects:', error);
    }
  };

  const handleFileUpload = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const allowedTypes = [
      'application/pdf',
      'application/msword',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      'text/plain',
    ];

    if (!allowedTypes.includes(file.type)) {
      toast.error('Chỉ hỗ trợ file PDF, Word (.doc, .docx) hoặc Text (.txt)');
      return;
    }

    if (file.size > 10 * 1024 * 1024) {
      toast.error('File không được vượt quá 10MB');
      return;
    }

    setDocumentLoading(true);
    setUploadedDocument(file);

    try {
      const content = await readFileContent(file);
      setDocumentContent(content);
      toast.success('Đã tải tài liệu thành công!');
    } catch (error) {
      toast.error('Không thể đọc file. Vui lòng thử lại.');
    } finally {
      setDocumentLoading(false);
    }
  };

  const readFileContent = (file) => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = (e) => resolve(e.target.result);
      reader.onerror = reject;
      reader.readAsText(file);
    });
  };

  const removeDocument = () => {
    setUploadedDocument(null);
    setDocumentContent('');
    if (fileInputRef.current) fileInputRef.current.value = '';
  };

  const handleGenerateQuestions = async () => {
    if (!topic && !documentContent) {
      toast.error('Vui lòng nhập chủ đề hoặc tải tài liệu lên');
      return;
    }

    if (!aiStatus.configured) {
      toast.error('AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.');
      return;
    }

    setLoading(true);
    try {
      const selectedSubject = subjects.find((s) => s.id === parseInt(selectedSubjectId));
      const subjectName = selectedSubject?.name || 'Toán';

      const questions = await aiService.generateQuestionsFromServer({
        subject: subjectName,
        topic: topic,
        difficulty: difficulty,
        cognitiveLevel: cognitiveLevel,
        questionType: questionType,
        count: questionCount,
        documentContent: documentContent,
        aiProvider: aiProvider || null,
      });

      setGeneratedQuestions(questions);
      toast.success(`Đã tạo ${questions.length} câu hỏi thành công!`);
    } catch (error) {
      toast.error(error.message || 'Có lỗi xảy ra khi tạo câu hỏi');
    } finally {
      setLoading(false);
    }
  };

  const handleSaveToQuestionBank = async () => {
    if (!selectedSubjectId) {
      toast.error('Vui lòng chọn môn học trước khi lưu');
      return;
    }

    setSavingQuestions(true);
    let savedCount = 0;

    try {
      for (const q of generatedQuestions) {
        const questionData = {
          content: q.content,
          type: questionType,
          difficulty: difficulty,
          cognitiveLevel: cognitiveLevel,
          subjectId: parseInt(selectedSubjectId),
          topicId: selectedTopicId ? parseInt(selectedTopicId) : null,
          grade: grade, // Required field
          points: 10,
          correctAnswer: questionType === 'SHORT_ANSWER' ? q.correctAnswer : null,
          expectedAnswer: questionType === 'SHORT_ANSWER' ? q.expectedAnswer : null,
          explanation: q.explanation,
          options: questionType === 'MULTIPLE_CHOICE'
            ? q.options.map((opt, idx) => ({
                content: opt,
                isCorrect: idx === q.correctAnswerIndex,
                order: idx,
              }))
            : [],
        };

        await questionService.createQuestion(questionData);
        savedCount++;
      }

      toast.success(`Đã lưu ${savedCount} câu hỏi vào ngân hàng câu hỏi!`);
      setGeneratedQuestions([]);
    } catch (error) {
      toast.error(`Đã lưu ${savedCount} câu hỏi. Lỗi: ${error.message}`);
    } finally {
      setSavingQuestions(false);
    }
  };

  const handleSendMessage = async () => {
    if (!inputMessage.trim()) return;

    if (!aiStatus.configured) {
      toast.error('AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.');
      return;
    }

    const userMessage = { role: 'user', content: inputMessage };
    setMessages([...messages, userMessage]);
    setInputMessage('');
    setLoading(true);

    try {
      const response = await aiService.chatFromServer(inputMessage);
      setMessages((prev) => [...prev, { role: 'assistant', content: response }]);
    } catch (error) {
      toast.error('Có lỗi xảy ra khi chat với AI');
    } finally {
      setLoading(false);
    }
  };

  const difficultyLabels = { EASY: 'Dễ', MEDIUM: 'Trung bình', HARD: 'Khó' };
  const cognitiveLevelLabels = { REMEMBER: 'Nhận biết', UNDERSTAND: 'Thông hiểu', APPLY: 'Vận dụng', ANALYZE: 'Vận dụng cao' };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900 flex items-center space-x-3">
            <SparklesIcon className="w-8 h-8 text-primary-600" />
            <span>AI Trợ giúp</span>
          </h1>
          <p className="text-gray-600 mt-1">Sử dụng AI để tạo câu hỏi, phân tích và hỗ trợ giảng dạy</p>
        </div>
        
        {/* AI Status */}
        <div className={`flex items-center gap-2 px-4 py-2 rounded-lg ${
          aiStatus.checking ? 'bg-gray-100 text-gray-600' :
          aiStatus.configured ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-700'
        }`}>
          {aiStatus.checking ? (
            <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-gray-600"></div>
          ) : aiStatus.configured ? (
            <CheckBadgeIcon className="w-5 h-5" />
          ) : (
            <ExclamationTriangleIcon className="w-5 h-5" />
          )}
          <span className="text-sm font-medium">
            {aiStatus.checking ? 'Đang kiểm tra...' : aiStatus.configured ? '✨ Google Gemini sẵn sàng' : 'AI chưa cấu hình'}
          </span>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex space-x-2 border-b border-gray-200">
        <button onClick={() => setActiveTab('generate')} className={`px-6 py-3 font-medium transition-colors flex items-center gap-2 ${activeTab === 'generate' ? 'text-primary-600 border-b-2 border-primary-600' : 'text-gray-600 hover:text-gray-900'}`}>
          <SparklesIcon className="w-5 h-5" />Sinh câu hỏi từ AI
        </button>
        <button onClick={() => setActiveTab('document')} className={`px-6 py-3 font-medium transition-colors flex items-center gap-2 ${activeTab === 'document' ? 'text-primary-600 border-b-2 border-primary-600' : 'text-gray-600 hover:text-gray-900'}`}>
          <DocumentTextIcon className="w-5 h-5" />Sinh từ tài liệu
        </button>
        <button onClick={() => setActiveTab('chat')} className={`px-6 py-3 font-medium transition-colors flex items-center gap-2 ${activeTab === 'chat' ? 'text-primary-600 border-b-2 border-primary-600' : 'text-gray-600 hover:text-gray-900'}`}>
          <PaperAirplaneIcon className="w-5 h-5" />Chat với AI
        </button>
      </div>


      {/* Generate Questions Tab */}
      {activeTab === 'generate' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
              <AcademicCapIcon className="w-5 h-5 text-primary-600" />Cấu hình sinh câu hỏi
            </h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Môn học *</label>
                <select value={selectedSubjectId} onChange={(e) => setSelectedSubjectId(e.target.value)} className="input-field">
                  <option value="">-- Chọn môn học --</option>
                  {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Chủ đề</label>
                <select value={selectedTopicId} onChange={(e) => setSelectedTopicId(e.target.value)} className="input-field" disabled={!selectedSubjectId}>
                  <option value="">-- Chọn chủ đề (tùy chọn) --</option>
                  {topics.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Nội dung/Chủ đề cụ thể *</label>
                <input type="text" value={topic} onChange={(e) => setTopic(e.target.value)} placeholder="VD: Phép cộng có nhớ, Từ đồng nghĩa..." className="input-field" />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Loại câu hỏi</label>
                  <select value={questionType} onChange={(e) => setQuestionType(e.target.value)} className="input-field">
                    <option value="MULTIPLE_CHOICE">Trắc nghiệm</option>
                    <option value="SHORT_ANSWER">Tự luận</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Số lượng</label>
                  <input type="number" value={questionCount} onChange={handleQuestionCountChange} min="1" max="20" className="input-field" />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Độ khó</label>
                  <select value={difficulty} onChange={(e) => setDifficulty(e.target.value)} className="input-field">
                    <option value="EASY">Dễ</option>
                    <option value="MEDIUM">Trung bình</option>
                    <option value="HARD">Khó</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Mức nhận thức</label>
                  <select value={cognitiveLevel} onChange={(e) => setCognitiveLevel(e.target.value)} className="input-field">
                    <option value="REMEMBER">Nhận biết</option>
                    <option value="UNDERSTAND">Thông hiểu</option>
                    <option value="APPLY">Vận dụng</option>
                    <option value="ANALYZE">Vận dụng cao</option>
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Khối học *</label>
                <select value={grade} onChange={(e) => setGrade(e.target.value)} className="input-field">
                  <option value="1">Lớp 1</option>
                  <option value="2">Lớp 2</option>
                  <option value="3">Lớp 3</option>
                  <option value="4">Lớp 4</option>
                  <option value="5">Lớp 5</option>
                  <option value="6">Lớp 6</option>
                  <option value="7">Lớp 7</option>
                  <option value="8">Lớp 8</option>
                  <option value="9">Lớp 9</option>
                  <option value="10">Lớp 10</option>
                  <option value="11">Lớp 11</option>
                  <option value="12">Lớp 12</option>
                </select>
              </div>
              <button onClick={handleGenerateQuestions} disabled={loading || !aiStatus.configured} className="w-full btn-primary flex items-center justify-center space-x-2 disabled:opacity-50">
                <SparklesIcon className="w-5 h-5" />
                <span>{loading ? 'Đang tạo...' : 'Tạo câu hỏi bằng AI'}</span>
              </button>
            </div>
          </div>

          <div className="lg:col-span-2 card">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900">Câu hỏi đã tạo ({generatedQuestions.length})</h3>
              {generatedQuestions.length > 0 && (
                <button onClick={handleSaveToQuestionBank} disabled={savingQuestions || !selectedSubjectId} className="btn-primary flex items-center gap-2">
                  <PlusIcon className="w-4 h-4" />{savingQuestions ? 'Đang lưu...' : 'Lưu vào ngân hàng'}
                </button>
              )}
            </div>
            {generatedQuestions.length > 0 ? (
              <div className="space-y-4 max-h-[600px] overflow-y-auto">
                {generatedQuestions.map((q, index) => (
                  <div key={index} className="p-4 bg-gray-50 rounded-lg border border-gray-200">
                    <div className="flex items-start justify-between mb-2">
                      <p className="font-medium text-gray-900">{index + 1}. {decodeHtmlEntities(q.content)}</p>
                      <div className="flex gap-1">
                        <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">{difficultyLabels[difficulty]}</span>
                        <span className="text-xs bg-green-100 text-green-700 px-2 py-0.5 rounded">{cognitiveLevelLabels[cognitiveLevel]}</span>
                      </div>
                    </div>
                    {questionType === 'MULTIPLE_CHOICE' && q.options && (
                      <div className="space-y-2 mt-3">
                        {q.options.map((option, optIndex) => (
                          <div key={optIndex} className={`p-2 rounded text-sm ${optIndex === q.correctAnswerIndex ? 'bg-green-100 text-green-800 font-medium border border-green-300' : 'bg-white border border-gray-200'}`}>
                            {String.fromCharCode(65 + optIndex)}. {option}
                            {optIndex === q.correctAnswerIndex && <CheckCircleIcon className="w-4 h-4 inline ml-2" />}
                          </div>
                        ))}
                      </div>
                    )}
                    {questionType === 'SHORT_ANSWER' && (
                      <div className="mt-3 p-2 bg-green-50 rounded border border-green-200">
                        <p className="text-sm text-green-800"><strong>Đáp số:</strong> {q.expectedAnswer || q.correctAnswer}</p>
                      </div>
                    )}
                    {q.explanation && <p className="text-sm text-gray-600 mt-3 italic bg-blue-50 p-2 rounded">💡 {q.explanation}</p>}
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-12 text-gray-500">
                <SparklesIcon className="w-16 h-16 mx-auto mb-4 text-gray-300" />
                <p>Chưa có câu hỏi nào được tạo</p>
                <p className="text-sm mt-2">Điền thông tin bên trái và nhấn "Tạo câu hỏi bằng AI"</p>
              </div>
            )}
          </div>
        </div>
      )}


      {/* Document Upload Tab */}
      {activeTab === 'document' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
              <BookOpenIcon className="w-5 h-5 text-primary-600" />Tải tài liệu lên
            </h3>
            <div className="space-y-4">
              <div onClick={() => fileInputRef.current?.click()} className={`border-2 border-dashed rounded-lg p-6 text-center cursor-pointer transition-colors ${uploadedDocument ? 'border-green-300 bg-green-50' : 'border-gray-300 hover:border-primary-400 hover:bg-primary-50'}`}>
                <input ref={fileInputRef} type="file" accept=".pdf,.doc,.docx,.txt" onChange={handleFileUpload} className="hidden" />
                {documentLoading ? (
                  <div className="flex flex-col items-center">
                    <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mb-2"></div>
                    <p className="text-gray-600">Đang đọc tài liệu...</p>
                  </div>
                ) : uploadedDocument ? (
                  <div className="flex flex-col items-center">
                    <DocumentTextIcon className="w-12 h-12 text-green-600 mb-2" />
                    <p className="font-medium text-green-700">{uploadedDocument.name}</p>
                    <p className="text-sm text-gray-500 mt-1">{(uploadedDocument.size / 1024).toFixed(1)} KB</p>
                    <button onClick={(e) => { e.stopPropagation(); removeDocument(); }} className="mt-2 text-sm text-red-600 hover:text-red-700">Xóa tài liệu</button>
                  </div>
                ) : (
                  <div className="flex flex-col items-center">
                    <DocumentArrowUpIcon className="w-12 h-12 text-gray-400 mb-2" />
                    <p className="text-gray-600">Click để tải tài liệu lên</p>
                    <p className="text-sm text-gray-400 mt-1">PDF, Word, Text (tối đa 10MB)</p>
                  </div>
                )}
              </div>
              {documentContent && (
                <div className="bg-gray-50 rounded-lg p-3 max-h-40 overflow-y-auto">
                  <p className="text-xs text-gray-500 mb-1">Nội dung tài liệu (preview):</p>
                  <p className="text-sm text-gray-700 whitespace-pre-wrap">{documentContent.substring(0, 500)}{documentContent.length > 500 && '...'}</p>
                </div>
              )}
              <hr className="my-4" />
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Môn học *</label>
                <select value={selectedSubjectId} onChange={(e) => setSelectedSubjectId(e.target.value)} className="input-field">
                  <option value="">-- Chọn môn học --</option>
                  {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Chủ đề trong tài liệu</label>
                <input type="text" value={topic} onChange={(e) => setTopic(e.target.value)} placeholder="VD: Tuần 5 - Phép nhân..." className="input-field" />
                <p className="text-xs text-gray-500 mt-1">Để trống nếu muốn AI tự xác định chủ đề từ tài liệu</p>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Loại câu hỏi</label>
                  <select value={questionType} onChange={(e) => setQuestionType(e.target.value)} className="input-field">
                    <option value="MULTIPLE_CHOICE">Trắc nghiệm</option>
                    <option value="SHORT_ANSWER">Tự luận</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Số lượng</label>
                  <input type="number" value={questionCount} onChange={handleQuestionCountChange} min="1" max="20" className="input-field" />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Độ khó</label>
                  <select value={difficulty} onChange={(e) => setDifficulty(e.target.value)} className="input-field">
                    <option value="EASY">Dễ</option>
                    <option value="MEDIUM">Trung bình</option>
                    <option value="HARD">Khó</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Mức nhận thức</label>
                  <select value={cognitiveLevel} onChange={(e) => setCognitiveLevel(e.target.value)} className="input-field">
                    <option value="REMEMBER">Nhận biết</option>
                    <option value="UNDERSTAND">Thông hiểu</option>
                    <option value="APPLY">Vận dụng</option>
                    <option value="ANALYZE">Vận dụng cao</option>
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">Khối học *</label>
                <select value={grade} onChange={(e) => setGrade(e.target.value)} className="input-field">
                  <option value="1">Lớp 1</option>
                  <option value="2">Lớp 2</option>
                  <option value="3">Lớp 3</option>
                  <option value="4">Lớp 4</option>
                  <option value="5">Lớp 5</option>
                  <option value="6">Lớp 6</option>
                  <option value="7">Lớp 7</option>
                  <option value="8">Lớp 8</option>
                  <option value="9">Lớp 9</option>
                  <option value="10">Lớp 10</option>
                  <option value="11">Lớp 11</option>
                  <option value="12">Lớp 12</option>
                </select>
              </div>
              <button onClick={handleGenerateQuestions} disabled={loading || !documentContent || !aiStatus.configured} className="w-full btn-primary flex items-center justify-center space-x-2 disabled:opacity-50">
                <SparklesIcon className="w-5 h-5" />
                <span>{loading ? 'Đang tạo...' : 'Sinh câu hỏi từ tài liệu'}</span>
              </button>
            </div>
          </div>

          <div className="lg:col-span-2 card">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900">Câu hỏi sinh từ tài liệu ({generatedQuestions.length})</h3>
              {generatedQuestions.length > 0 && (
                <button onClick={handleSaveToQuestionBank} disabled={savingQuestions || !selectedSubjectId} className="btn-primary flex items-center gap-2">
                  <PlusIcon className="w-4 h-4" />{savingQuestions ? 'Đang lưu...' : 'Lưu vào ngân hàng'}
                </button>
              )}
            </div>
            {generatedQuestions.length > 0 ? (
              <div className="space-y-4 max-h-[600px] overflow-y-auto">
                {generatedQuestions.map((q, index) => (
                  <div key={index} className="p-4 bg-gray-50 rounded-lg border border-gray-200">
                    <div className="flex items-start justify-between mb-2">
                      <p className="font-medium text-gray-900">{index + 1}. {decodeHtmlEntities(q.content)}</p>
                      <div className="flex gap-1">
                        <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">{difficultyLabels[difficulty]}</span>
                        <span className="text-xs bg-green-100 text-green-700 px-2 py-0.5 rounded">{cognitiveLevelLabels[cognitiveLevel]}</span>
                      </div>
                    </div>
                    {questionType === 'MULTIPLE_CHOICE' && q.options && (
                      <div className="space-y-2 mt-3">
                        {q.options.map((option, optIndex) => (
                          <div key={optIndex} className={`p-2 rounded text-sm ${optIndex === q.correctAnswerIndex ? 'bg-green-100 text-green-800 font-medium border border-green-300' : 'bg-white border border-gray-200'}`}>
                            {String.fromCharCode(65 + optIndex)}. {option}
                            {optIndex === q.correctAnswerIndex && <CheckCircleIcon className="w-4 h-4 inline ml-2" />}
                          </div>
                        ))}
                      </div>
                    )}
                    {questionType === 'SHORT_ANSWER' && (
                      <div className="mt-3 p-2 bg-green-50 rounded border border-green-200">
                        <p className="text-sm text-green-800"><strong>Đáp số:</strong> {q.expectedAnswer || q.correctAnswer}</p>
                      </div>
                    )}
                    {q.explanation && <p className="text-sm text-gray-600 mt-3 italic bg-blue-50 p-2 rounded">💡 {q.explanation}</p>}
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-center py-12 text-gray-500">
                <DocumentTextIcon className="w-16 h-16 mx-auto mb-4 text-gray-300" />
                <p>Chưa có câu hỏi nào được tạo</p>
                <p className="text-sm mt-2">Tải tài liệu lên và nhấn "Sinh câu hỏi từ tài liệu"</p>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Chat Tab */}
      {activeTab === 'chat' && (
        <div className="card h-[600px] flex flex-col">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Chat với AI Trợ lý</h3>
          <div className="flex-1 overflow-y-auto space-y-4 mb-4">
            {messages.map((msg, index) => (
              <div key={index} className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
                <div className={`max-w-[70%] p-4 rounded-lg ${msg.role === 'user' ? 'bg-primary-600 text-white' : 'bg-gray-100 text-gray-900'}`}>
                  {msg.content}
                </div>
              </div>
            ))}
            {loading && (
              <div className="flex justify-start">
                <div className="bg-gray-100 p-4 rounded-lg">
                  <div className="flex space-x-2">
                    <div className="w-2 h-2 bg-gray-400 rounded-full animate-bounce"></div>
                    <div className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.2s' }}></div>
                    <div className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.4s' }}></div>
                  </div>
                </div>
              </div>
            )}
          </div>
          <div className="flex space-x-2">
            <input type="text" value={inputMessage} onChange={(e) => setInputMessage(e.target.value)} onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()} placeholder="Nhập tin nhắn..." className="flex-1 input-field" disabled={!aiStatus.configured} />
            <button onClick={handleSendMessage} disabled={loading || !aiStatus.configured} className="btn-primary px-6 disabled:opacity-50">
              <PaperAirplaneIcon className="w-5 h-5" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default AIAssistant;
