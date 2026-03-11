import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ClipboardDocumentListIcon,
  ClockIcon,
  PlayIcon,
  DocumentCheckIcon,
  EyeIcon,
  CalendarIcon,
  TrophyIcon,
  AcademicCapIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';

const TakeTest = () => {
  const navigate = useNavigate();
  const [tests, setTests] = useState([]);
  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('available');

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [testsResponse, submissionsResponse] = await Promise.all([
        api.get('/student/classroom-tests'),
        api.get('/student/my-submissions'),
      ]);
      setTests(testsResponse.data.data || []);
      setSubmissions(submissionsResponse.data.data || []);
    } catch (error) {
      console.error('Error fetching data:', error);
      if (error.response?.status !== 400) {
        toast.error('Không thể tải danh sách bài kiểm tra');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleStartTest = (testId) => {
    navigate(`/student/take-test/${testId}`);
  };

  const handleViewResult = (submissionId) => {
    navigate(`/student/test-result/${submissionId}`);
  };

  // Check if student already completed this test
  const getSubmissionForTest = (testId) => {
    return submissions.find((sub) => sub.testId === testId);
  };

  const getTestStatus = (test) => {
    const now = new Date();
    const startTime = test.startTime ? new Date(test.startTime) : null;
    const endTime = test.endTime ? new Date(test.endTime) : null;

    // Check if already completed
    const existingSubmission = getSubmissionForTest(test.id);
    if (existingSubmission) {
      return {
        canTake: false,
        label: 'Đã hoàn thành',
        class: 'bg-blue-100 text-blue-700',
        submissionId: existingSubmission.id,
      };
    }

    if (test.status !== 'PUBLISHED' && test.status !== 'ONGOING') {
      return { canTake: false, label: 'Chưa mở', class: 'bg-gray-100 text-gray-600' };
    }
    if (startTime && now < startTime) {
      return { canTake: false, label: 'Chưa đến giờ', class: 'bg-yellow-100 text-yellow-700' };
    }
    if (endTime && now > endTime) {
      return { canTake: false, label: 'Đã hết hạn', class: 'bg-red-100 text-red-700' };
    }
    return { canTake: true, label: 'Có thể làm', class: 'bg-green-100 text-green-700' };
  };

  const getScoreColor = (percentage) => {
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getGrade = (percentage) => {
    if (percentage >= 90) return 'Xuất sắc';
    if (percentage >= 80) return 'Giỏi';
    if (percentage >= 70) return 'Khá';
    if (percentage >= 50) return 'Trung bình';
    return 'Cần cố gắng';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Bài kiểm tra</h1>
        <p className="text-gray-600 mt-1">Chọn bài kiểm tra để bắt đầu làm bài hoặc xem kết quả</p>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-gray-200">
        <button
          onClick={() => setActiveTab('available')}
          className={`px-6 py-3 text-sm font-medium border-b-2 transition-colors ${
            activeTab === 'available'
              ? 'border-primary-500 text-primary-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <div className="flex items-center gap-2">
            <ClipboardDocumentListIcon className="w-5 h-5" />
            Bài kiểm tra có sẵn ({tests.length})
          </div>
        </button>
        <button
          onClick={() => setActiveTab('completed')}
          className={`px-6 py-3 text-sm font-medium border-b-2 transition-colors ${
            activeTab === 'completed'
              ? 'border-primary-500 text-primary-600'
              : 'border-transparent text-gray-500 hover:text-gray-700'
          }`}
        >
          <div className="flex items-center gap-2">
            <DocumentCheckIcon className="w-5 h-5" />
            Đã hoàn thành ({submissions.length})
          </div>
        </button>
      </div>


      {/* Available Tests Grid */}
      {activeTab === 'available' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {tests.map((test) => {
            const status = getTestStatus(test);
            return (
              <div
                key={test.id}
                className="card hover:shadow-lg transition-all border-2 border-transparent hover:border-primary-300"
              >
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <h3 className="text-lg font-bold text-gray-900 mb-2">{test.title}</h3>
                    <p className="text-sm text-gray-600 line-clamp-2">
                      {test.description || 'Không có mô tả'}
                    </p>
                  </div>
                  <span className={`px-2 py-1 rounded-full text-xs font-medium ${status.class}`}>
                    {status.label}
                  </span>
                </div>

                <div className="space-y-3 mb-4">
                  <div className="flex items-center text-sm text-gray-600">
                    <AcademicCapIcon className="w-4 h-4 mr-2" />
                    <span>{test.subject?.name || 'Chưa xác định'}</span>
                  </div>
                  <div className="flex items-center text-sm text-gray-600">
                    <ClockIcon className="w-4 h-4 mr-2" />
                    <span>{test.duration} phút</span>
                    <span className="mx-2">•</span>
                    <span>{test.questionCount || 0} câu hỏi</span>
                  </div>
                  <div className="flex items-center text-sm text-gray-600">
                    <TrophyIcon className="w-4 h-4 mr-2" />
                    <span>{test.totalPoints} điểm</span>
                  </div>
                </div>

                {test.startTime && (
                  <div className="flex items-center gap-2 text-sm text-green-600 mb-2">
                    <CalendarIcon className="w-4 h-4" />
                    <span>Bắt đầu: {new Date(test.startTime).toLocaleString('vi-VN')}</span>
                  </div>
                )}
                {test.endTime && (
                  <div className="flex items-center gap-2 text-sm text-red-600 mb-4">
                    <CalendarIcon className="w-4 h-4" />
                    <span>Hạn chót: {new Date(test.endTime).toLocaleString('vi-VN')}</span>
                  </div>
                )}

                {status.canTake ? (
                  <button
                    onClick={() => handleStartTest(test.id)}
                    className="w-full btn-primary flex items-center justify-center space-x-2"
                  >
                    <PlayIcon className="w-5 h-5" />
                    <span>Bắt đầu làm bài</span>
                  </button>
                ) : status.submissionId ? (
                  <button
                    onClick={() => handleViewResult(status.submissionId)}
                    className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 flex items-center justify-center space-x-2"
                  >
                    <EyeIcon className="w-5 h-5" />
                    <span>Xem kết quả</span>
                  </button>
                ) : (
                  <button
                    disabled
                    className="w-full px-4 py-2 bg-gray-100 text-gray-400 rounded-lg cursor-not-allowed flex items-center justify-center space-x-2"
                  >
                    <PlayIcon className="w-5 h-5" />
                    <span>{status.label}</span>
                  </button>
                )}
              </div>
            );
          })}

          {tests.length === 0 && (
            <div className="col-span-full text-center py-12">
              <ClipboardDocumentListIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
              <p className="text-gray-500 mb-2">Chưa có bài kiểm tra nào</p>
              <p className="text-sm text-gray-400">
                Hãy tham gia lớp học để xem bài kiểm tra từ giáo viên!
              </p>
            </div>
          )}
        </div>
      )}


      {/* Completed Tests Grid */}
      {activeTab === 'completed' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {submissions.map((submission) => {
            const percentage =
              submission.totalPoints > 0
                ? Math.round((submission.score * 100) / submission.totalPoints)
                : 0;
            return (
              <div
                key={submission.id}
                className="card hover:shadow-lg transition-all border-2 border-transparent hover:border-primary-300"
              >
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <h3 className="text-lg font-bold text-gray-900 mb-2">
                      {submission.testTitle || 'Bài kiểm tra'}
                    </h3>
                    <p className="text-sm text-gray-600">{submission.subjectName || ''}</p>
                  </div>
                  <div className="p-3 bg-green-100 rounded-lg">
                    <DocumentCheckIcon className="w-6 h-6 text-green-600" />
                  </div>
                </div>

                {/* Score Display */}
                <div className="mb-4 p-4 bg-gray-50 rounded-lg text-center">
                  <p className={`text-4xl font-bold ${getScoreColor(percentage)}`}>{percentage}%</p>
                  <p className="text-gray-600 text-sm mt-1">
                    {submission.score}/{submission.totalPoints} điểm
                  </p>
                  <p className={`text-sm font-medium mt-1 ${getScoreColor(percentage)}`}>
                    {getGrade(percentage)}
                  </p>
                </div>

                <div className="space-y-2 mb-4">
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-gray-600">Câu đúng:</span>
                    <span className="font-medium text-green-600">{submission.correctAnswers}</span>
                  </div>
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-gray-600">Câu sai:</span>
                    <span className="font-medium text-red-600">{submission.wrongAnswers}</span>
                  </div>
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-gray-600">Thời gian nộp:</span>
                    <span className="font-medium text-gray-700">
                      {submission.submittedAt
                        ? new Date(submission.submittedAt).toLocaleString('vi-VN')
                        : 'N/A'}
                    </span>
                  </div>
                </div>

                <button
                  onClick={() => handleViewResult(submission.id)}
                  className="w-full btn-primary flex items-center justify-center space-x-2"
                >
                  <EyeIcon className="w-5 h-5" />
                  <span>Xem kết quả chi tiết</span>
                </button>
              </div>
            );
          })}

          {submissions.length === 0 && (
            <div className="col-span-full text-center py-12">
              <DocumentCheckIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
              <p className="text-gray-500 mb-2">Chưa có bài kiểm tra nào đã hoàn thành</p>
              <p className="text-sm text-gray-400">Hãy làm bài kiểm tra để xem kết quả!</p>
            </div>
          )}
        </div>
      )}

      {/* Instructions */}
      <div className="card bg-gradient-to-r from-blue-50 to-purple-50 border-blue-200">
        <h3 className="text-lg font-semibold text-gray-900 mb-3">📌 Hướng dẫn làm bài</h3>
        <ul className="space-y-2 text-sm text-gray-700">
          <li className="flex items-start">
            <span className="mr-2">1.</span>
            <span>Đọc kỹ đề bài trước khi làm</span>
          </li>
          <li className="flex items-start">
            <span className="mr-2">2.</span>
            <span>Làm bài trong thời gian quy định</span>
          </li>
          <li className="flex items-start">
            <span className="mr-2">3.</span>
            <span>Kiểm tra lại trước khi nộp bài</span>
          </li>
          <li className="flex items-start">
            <span className="mr-2">4.</span>
            <span>Sau khi nộp bài, bạn sẽ xem được kết quả ngay</span>
          </li>
        </ul>
      </div>
    </div>
  );
};

export default TakeTest;
