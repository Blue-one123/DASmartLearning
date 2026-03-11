import { useState, useEffect } from 'react';
import {
  ChartBarIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  AcademicCapIcon,
  ArrowTrendingDownIcon,
  LightBulbIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';

const StudentAnalysisTab = ({ classroomId }) => {
  const [students, setStudents] = useState([]);
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadingAnalysis, setLoadingAnalysis] = useState(false);

  useEffect(() => {
    fetchStudents();
  }, [classroomId]);

  const fetchStudents = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/teacher/classrooms/${classroomId}/students`);
      setStudents(response.data.data || []);
    } catch (error) {
      console.error('Error fetching students:', error);
      toast.error('Không thể tải danh sách học sinh');
    } finally {
      setLoading(false);
    }
  };

  const fetchStudentAnalysis = async (studentId) => {
    try {
      setLoadingAnalysis(true);
      const response = await api.get(`/teacher/classrooms/${classroomId}/students/${studentId}/analysis`);
      setAnalysis(response.data.data);
    } catch (error) {
      console.error('Error fetching analysis:', error);
      toast.error('Không thể tải phân tích học sinh');
    } finally {
      setLoadingAnalysis(false);
    }
  };

  const handleSelectStudent = (student) => {
    setSelectedStudent(student);
    fetchStudentAnalysis(student.id);
  };

  const getPerformanceColor = (rate) => {
    if (rate >= 80) return 'text-green-600 bg-green-100';
    if (rate >= 60) return 'text-yellow-600 bg-yellow-100';
    return 'text-red-600 bg-red-100';
  };

  const getPerformanceLabel = (rate) => {
    if (rate >= 80) return 'Tốt';
    if (rate >= 60) return 'Trung bình';
    return 'Cần cải thiện';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-2 mb-4">
        <ChartBarIcon className="w-6 h-6 text-primary-600" />
        <h3 className="text-lg font-semibold text-gray-900">Phân tích năng lực học sinh</h3>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Student List */}
        <div className="lg:col-span-1">
          <div className="bg-white border border-gray-200 rounded-lg">
            <div className="p-4 border-b border-gray-200">
              <h4 className="font-medium text-gray-900">Chọn học sinh</h4>
            </div>
            <div className="max-h-[500px] overflow-y-auto">
              {students.length > 0 ? (
                <div className="divide-y divide-gray-200">
                  {students.map((student) => (
                    <button
                      key={student.id}
                      onClick={() => handleSelectStudent(student)}
                      className={`w-full p-4 text-left hover:bg-gray-50 transition-colors ${
                        selectedStudent?.id === student.id ? 'bg-primary-50 border-l-4 border-primary-600' : ''
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <div className="w-10 h-10 bg-primary-100 rounded-full flex items-center justify-center">
                          <span className="text-primary-700 font-semibold">
                            {student.fullName?.charAt(0) || 'H'}
                          </span>
                        </div>
                        <div>
                          <p className="font-medium text-gray-900">{student.fullName}</p>
                          <p className="text-sm text-gray-500">{student.username}</p>
                        </div>
                      </div>
                    </button>
                  ))}
                </div>
              ) : (
                <div className="p-8 text-center text-gray-500">
                  Chưa có học sinh trong lớp
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Analysis Results */}
        <div className="lg:col-span-2">
          {selectedStudent ? (
            loadingAnalysis ? (
              <div className="flex items-center justify-center py-12">
                <div className="loading-spinner"></div>
              </div>
            ) : analysis ? (
              <div className="space-y-4">
                {/* Overview */}
                <div className="bg-white border border-gray-200 rounded-lg p-4">
                  <div className="flex items-center justify-between mb-4">
                    <h4 className="font-semibold text-gray-900">
                      Tổng quan: {selectedStudent.fullName}
                    </h4>
                    <span className={`px-3 py-1 rounded-full text-sm font-medium ${getPerformanceColor(analysis.overallCorrectRate)}`}>
                      {getPerformanceLabel(analysis.overallCorrectRate)}
                    </span>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    <div className="text-center p-3 bg-gray-50 rounded-lg">
                      <p className="text-2xl font-bold text-primary-600">{analysis.totalTests}</p>
                      <p className="text-sm text-gray-500">Bài đã làm</p>
                    </div>
                    <div className="text-center p-3 bg-gray-50 rounded-lg">
                      <p className="text-2xl font-bold text-green-600">{analysis.totalCorrect}</p>
                      <p className="text-sm text-gray-500">Câu đúng</p>
                    </div>
                    <div className="text-center p-3 bg-gray-50 rounded-lg">
                      <p className="text-2xl font-bold text-red-600">{analysis.totalWrong}</p>
                      <p className="text-sm text-gray-500">Câu sai</p>
                    </div>
                    <div className="text-center p-3 bg-gray-50 rounded-lg">
                      <p className="text-2xl font-bold text-blue-600">{analysis.overallCorrectRate}%</p>
                      <p className="text-sm text-gray-500">Tỷ lệ đúng</p>
                    </div>
                  </div>
                </div>

                {/* Weak Topics */}
                {analysis.weakTopics && analysis.weakTopics.length > 0 && (
                  <div className="bg-white border border-gray-200 rounded-lg p-4">
                    <div className="flex items-center gap-2 mb-4">
                      <ExclamationTriangleIcon className="w-5 h-5 text-red-500" />
                      <h4 className="font-semibold text-gray-900">Chủ đề cần cải thiện</h4>
                    </div>
                    <div className="space-y-3">
                      {analysis.weakTopics.map((topic, index) => (
                        <div key={index} className="flex items-center justify-between p-3 bg-red-50 rounded-lg">
                          <div>
                            <p className="font-medium text-gray-900">{topic.topicName}</p>
                            <p className="text-sm text-gray-500">{topic.subjectName}</p>
                          </div>
                          <div className="text-right">
                            <p className="text-red-600 font-semibold">{topic.correctRate}% đúng</p>
                            <p className="text-xs text-gray-500">{topic.wrongCount}/{topic.totalCount} câu sai</p>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                {/* Weak Difficulty Levels */}
                {analysis.weakDifficulties && analysis.weakDifficulties.length > 0 && (
                  <div className="bg-white border border-gray-200 rounded-lg p-4">
                    <div className="flex items-center gap-2 mb-4">
                      <ArrowTrendingDownIcon className="w-5 h-5 text-orange-500" />
                      <h4 className="font-semibold text-gray-900">Mức độ khó cần luyện tập</h4>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                      {analysis.weakDifficulties.map((diff, index) => (
                        <div key={index} className="p-3 bg-orange-50 rounded-lg">
                          <p className="font-medium text-gray-900">{diff.difficultyLabel}</p>
                          <p className="text-orange-600 font-semibold">{diff.correctRate}% đúng</p>
                          <p className="text-xs text-gray-500">{diff.wrongCount} câu sai</p>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                {/* Weak Cognitive Levels */}
                {analysis.weakCognitiveLevels && analysis.weakCognitiveLevels.length > 0 && (
                  <div className="bg-white border border-gray-200 rounded-lg p-4">
                    <div className="flex items-center gap-2 mb-4">
                      <AcademicCapIcon className="w-5 h-5 text-purple-500" />
                      <h4 className="font-semibold text-gray-900">Mức độ nhận thức cần cải thiện</h4>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                      {analysis.weakCognitiveLevels.map((level, index) => (
                        <div key={index} className="p-3 bg-purple-50 rounded-lg">
                          <p className="font-medium text-gray-900">{level.cognitiveLevelLabel}</p>
                          <p className="text-purple-600 font-semibold">{level.correctRate}% đúng</p>
                          <p className="text-xs text-gray-500">{level.wrongCount} câu sai</p>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                {/* Recommendations */}
                {analysis.recommendations && analysis.recommendations.length > 0 && (
                  <div className="bg-white border border-gray-200 rounded-lg p-4">
                    <div className="flex items-center gap-2 mb-4">
                      <LightBulbIcon className="w-5 h-5 text-yellow-500" />
                      <h4 className="font-semibold text-gray-900">Đề xuất cho giáo viên</h4>
                    </div>
                    <ul className="space-y-2">
                      {analysis.recommendations.map((rec, index) => (
                        <li key={index} className="flex items-start gap-2 text-gray-700">
                          <CheckCircleIcon className="w-5 h-5 text-green-500 flex-shrink-0 mt-0.5" />
                          <span>{rec}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                )}

                {/* No data message */}
                {analysis.totalTests === 0 && (
                  <div className="bg-gray-50 rounded-lg p-8 text-center">
                    <AcademicCapIcon className="w-12 h-12 mx-auto text-gray-300 mb-3" />
                    <p className="text-gray-500">Học sinh chưa làm bài kiểm tra nào</p>
                  </div>
                )}
              </div>
            ) : (
              <div className="bg-gray-50 rounded-lg p-8 text-center">
                <p className="text-gray-500">Không có dữ liệu phân tích</p>
              </div>
            )
          ) : (
            <div className="bg-gray-50 rounded-lg p-12 text-center">
              <ChartBarIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
              <p className="text-gray-500 text-lg">Chọn một học sinh để xem phân tích</p>
              <p className="text-gray-400 text-sm mt-2">
                Phân tích sẽ hiển thị điểm mạnh, điểm yếu và đề xuất cải thiện
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default StudentAnalysisTab;
