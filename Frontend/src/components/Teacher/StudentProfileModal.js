import { useState, useEffect } from 'react';
import { Line } from 'react-chartjs-2';
import {
  XMarkIcon,
  TrophyIcon,
  FireIcon,
  AcademicCapIcon,
  ChartBarIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import '../../utils/chartConfig';

const StudentProfileModal = ({ studentId, onClose }) => {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (studentId) {
      fetchStudentProfile();
    }
  }, [studentId]);

  const fetchStudentProfile = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getStudentProfile(studentId);
      setProfile(response.data);
    } catch (error) {
      console.error('Error fetching student profile:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể tải hồ sơ học sinh';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy học sinh';
        // Close modal after showing error
        setTimeout(() => onClose(), 2000);
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền xem hồ sơ học sinh này';
        setTimeout(() => onClose(), 2000);
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  if (!studentId) return null;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl max-w-4xl w-full max-h-[90vh] overflow-y-auto">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200 sticky top-0 bg-white z-10">
          <h2 className="text-2xl font-bold text-gray-900">Hồ sơ học sinh</h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
            aria-label="Đóng"
          >
            <XMarkIcon className="w-6 h-6 text-gray-500" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6">
          {loading ? (
            <div className="flex items-center justify-center py-12">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
            </div>
          ) : profile ? (
            <div className="space-y-6">
              {/* Student Info Header */}
              <div className="bg-gradient-to-br from-primary-50 to-blue-50 rounded-lg p-6">
                <div className="flex items-start justify-between">
                  <div>
                    <h3 className="text-2xl font-bold text-gray-900">{profile.fullName}</h3>
                    <p className="text-gray-600 mt-1">Mã học sinh: {profile.studentCode}</p>
                  </div>
                  <div className="text-right">
                    <div className="text-3xl font-bold text-primary-600">
                      {profile.avgScore ? profile.avgScore.toFixed(1) : 'N/A'}
                    </div>
                    <div className="text-sm text-gray-600">Điểm trung bình</div>
                  </div>
                </div>
              </div>

              {/* Metrics Badges */}
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {/* XP Badge */}
                <div className="bg-white border-2 border-yellow-200 rounded-lg p-4 flex items-center space-x-3">
                  <div className="bg-yellow-100 p-3 rounded-full">
                    <TrophyIcon className="w-6 h-6 text-yellow-600" />
                  </div>
                  <div>
                    <div className="text-2xl font-bold text-gray-900">{profile.totalXP || 0}</div>
                    <div className="text-sm text-gray-600">Tổng XP</div>
                  </div>
                </div>

                {/* Level Badge */}
                <div className="bg-white border-2 border-blue-200 rounded-lg p-4 flex items-center space-x-3">
                  <div className="bg-blue-100 p-3 rounded-full">
                    <AcademicCapIcon className="w-6 h-6 text-blue-600" />
                  </div>
                  <div>
                    <div className="text-2xl font-bold text-gray-900">Level {profile.level || 1}</div>
                    <div className="text-sm text-gray-600">Cấp độ</div>
                  </div>
                </div>

                {/* Streak Badge */}
                <div className="bg-white border-2 border-orange-200 rounded-lg p-4 flex items-center space-x-3">
                  <div className="bg-orange-100 p-3 rounded-full">
                    <FireIcon className="w-6 h-6 text-orange-600" />
                  </div>
                  <div>
                    <div className="text-2xl font-bold text-gray-900">{profile.streak || 0}</div>
                    <div className="text-sm text-gray-600">Ngày liên tiếp</div>
                  </div>
                </div>
              </div>

              {/* Progress Chart */}
              {profile.progressChart && profile.progressChart.labels && profile.progressChart.labels.length > 0 && (
                <div className="bg-white border border-gray-200 rounded-lg p-6">
                  <div className="flex items-center space-x-2 mb-4">
                    <ChartBarIcon className="w-5 h-5 text-primary-600" />
                    <h3 className="text-lg font-semibold text-gray-900">Biểu đồ tiến độ</h3>
                  </div>
                  <div className="h-64">
                    <Line
                      data={{
                        labels: profile.progressChart.labels,
                        datasets: [
                          {
                            label: 'Điểm số',
                            data: profile.progressChart.scores,
                            borderColor: 'rgb(59, 130, 246)',
                            backgroundColor: 'rgba(59, 130, 246, 0.1)',
                            tension: 0.4,
                            fill: true,
                          },
                        ],
                      }}
                      options={{
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: {
                          legend: {
                            display: false,
                          },
                          tooltip: {
                            callbacks: {
                              label: function(context) {
                                return 'Điểm: ' + context.parsed.y.toFixed(1);
                              }
                            }
                          }
                        },
                        scales: {
                          y: {
                            beginAtZero: true,
                            max: 10,
                            ticks: {
                              stepSize: 2,
                            },
                          },
                        },
                      }}
                    />
                  </div>
                  <p className="text-sm text-gray-600 mt-2 text-center">
                    Kỳ: {profile.progressChart.period || 'Tất cả'}
                  </p>
                </div>
              )}

              {/* Recent Tests */}
              {profile.recentTests && profile.recentTests.length > 0 && (
                <div className="bg-white border border-gray-200 rounded-lg p-6">
                  <h3 className="text-lg font-semibold text-gray-900 mb-4">Bài kiểm tra gần đây</h3>
                  <div className="overflow-x-auto">
                    <table className="min-w-full divide-y divide-gray-200">
                      <thead className="bg-gray-50">
                        <tr>
                          <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Tên bài kiểm tra
                          </th>
                          <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Chủ đề
                          </th>
                          <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Ngày làm
                          </th>
                          <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Điểm
                          </th>
                        </tr>
                      </thead>
                      <tbody className="bg-white divide-y divide-gray-200">
                        {profile.recentTests
                          .sort((a, b) => new Date(b.completedAt) - new Date(a.completedAt))
                          .map((test, index) => (
                            <tr key={index} className="hover:bg-gray-50">
                              <td className="px-4 py-3 text-sm text-gray-900">{test.testName}</td>
                              <td className="px-4 py-3 text-sm text-gray-600">{test.topicName || 'N/A'}</td>
                              <td className="px-4 py-3 text-sm text-gray-600">
                                {new Date(test.completedAt).toLocaleDateString('vi-VN')}
                              </td>
                              <td className="px-4 py-3 text-sm">
                                <span
                                  className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                                    test.score >= 8
                                      ? 'bg-green-100 text-green-800'
                                      : test.score >= 6.5
                                      ? 'bg-yellow-100 text-yellow-800'
                                      : test.score >= 5
                                      ? 'bg-orange-100 text-orange-800'
                                      : 'bg-red-100 text-red-800'
                                  }`}
                                >
                                  {test.score ? test.score.toFixed(1) : 'N/A'}
                                </span>
                              </td>
                            </tr>
                          ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* Weak Topics */}
              {profile.weakTopics && profile.weakTopics.length > 0 && (
                <div className="bg-red-50 border border-red-200 rounded-lg p-6">
                  <div className="flex items-center space-x-2 mb-4">
                    <ExclamationTriangleIcon className="w-5 h-5 text-red-600" />
                    <h3 className="text-lg font-semibold text-red-900">Chủ đề cần cải thiện</h3>
                  </div>
                  <div className="space-y-3">
                    {profile.weakTopics.map((topic, index) => (
                      <div key={index} className="bg-white rounded-lg p-4 border border-red-200">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center space-x-3">
                            <div className="bg-red-100 p-2 rounded-full">
                              <ExclamationTriangleIcon className="w-4 h-4 text-red-600" />
                            </div>
                            <span className="text-gray-900 font-medium">{topic}</span>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                  <div className="mt-4 bg-blue-50 border border-blue-200 rounded-lg p-4">
                    <h4 className="font-semibold text-blue-900 mb-2">💡 Đề xuất</h4>
                    <ul className="text-sm text-blue-800 space-y-1">
                      <li>• Giao thêm bài tập về các chủ đề này</li>
                      <li>• Tổ chức buổi ôn tập riêng</li>
                      <li>• Khuyến khích học sinh xem lại tài liệu</li>
                      <li>• Theo dõi tiến độ cải thiện trong các bài kiểm tra tiếp theo</li>
                    </ul>
                  </div>
                </div>
              )}

              {/* Empty State for No Data */}
              {(!profile.recentTests || profile.recentTests.length === 0) &&
                (!profile.weakTopics || profile.weakTopics.length === 0) &&
                (!profile.progressChart || !profile.progressChart.labels || profile.progressChart.labels.length === 0) && (
                  <div className="text-center py-12">
                    <AcademicCapIcon className="w-16 h-16 text-gray-300 mx-auto mb-4" />
                    <p className="text-gray-500">Chưa có dữ liệu học tập</p>
                  </div>
                )}
            </div>
          ) : (
            <div className="text-center py-12">
              <p className="text-gray-500">Không tìm thấy thông tin học sinh</p>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-gray-200 sticky bottom-0 bg-white">
          <button
            onClick={onClose}
            className="w-full btn-secondary"
          >
            Đóng
          </button>
        </div>
      </div>
    </div>
  );
};

export default StudentProfileModal;
