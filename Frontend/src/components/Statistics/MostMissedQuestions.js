import { useState, useEffect } from 'react';
import {
  ExclamationTriangleIcon,
  EyeIcon,
} from '@heroicons/react/24/outline';
import statisticsService from '../../services/statisticsService';
import toast from 'react-hot-toast';
import { SkeletonLoader, EmptyState } from '../Common';

/**
 * MostMissedQuestions - Hiển thị danh sách câu hỏi sai nhiều nhất
 * Requirements: 8.2
 */
const MostMissedQuestions = ({ limit = 10, onViewQuestion }) => {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedLimit, setSelectedLimit] = useState(limit);

  useEffect(() => {
    fetchMostMissedQuestions();
  }, [selectedLimit]);

  const fetchMostMissedQuestions = async () => {
    try {
      setLoading(true);
      const response = await statisticsService.getMostMissedQuestions(selectedLimit);
      setQuestions(response.data || []);
    } catch (error) {
      console.error('Error fetching most missed questions:', error);
      toast.error(error.userMessage || 'Không thể tải danh sách câu hỏi sai nhiều nhất');
    } finally {
      setLoading(false);
    }
  };

  // Get difficulty badge
  const getDifficultyBadge = (difficulty) => {
    const styles = {
      EASY: 'bg-green-100 text-green-800',
      MEDIUM: 'bg-yellow-100 text-yellow-800',
      HARD: 'bg-red-100 text-red-800',
    };
    const labels = {
      EASY: 'Dễ',
      MEDIUM: 'TB',
      HARD: 'Khó',
    };
    return (
      <span className={`inline-flex px-2 py-1 text-xs font-medium rounded-full ${styles[difficulty] || 'bg-gray-100 text-gray-800'}`}>
        {labels[difficulty] || difficulty}
      </span>
    );
  };

  // Get incorrect percentage color
  const getPercentageColor = (percentage) => {
    if (percentage <= 30) return 'text-green-600';
    if (percentage <= 60) return 'text-yellow-600';
    return 'text-red-600';
  };

  // Get progress bar color
  const getProgressBarColor = (percentage) => {
    if (percentage <= 30) return 'bg-green-500';
    if (percentage <= 60) return 'bg-yellow-500';
    return 'bg-red-500';
  };

  if (loading) {
    return (
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <div className="skeleton h-6 w-48 rounded"></div>
          <div className="skeleton h-8 w-24 rounded"></div>
        </div>
        <SkeletonLoader type="table-row" count={5} />
      </div>
    );
  }

  return (
    <div className="card">
      {/* Header */}
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-lg font-semibold text-gray-900 flex items-center gap-2">
          <ExclamationTriangleIcon className="w-5 h-5 text-red-500" />
          Câu hỏi sai nhiều nhất
        </h3>
        <select
          value={selectedLimit}
          onChange={(e) => setSelectedLimit(Number(e.target.value))}
          className="input w-auto py-1 px-3 text-sm"
        >
          <option value={5}>Top 5</option>
          <option value={10}>Top 10</option>
          <option value={20}>Top 20</option>
          <option value={50}>Top 50</option>
        </select>
      </div>

      {/* Empty State */}
      {questions.length === 0 && (
        <EmptyState
          iconType="chart"
          title="Chưa có dữ liệu thống kê"
          description="Dữ liệu sẽ xuất hiện khi học sinh bắt đầu làm bài kiểm tra"
        />
      )}

      {/* Questions List */}
      {questions.length > 0 && (
        <div className="space-y-3">
          {questions.map((question, index) => (
            <div
              key={question.questionId || index}
              className="p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors"
            >
              <div className="flex items-start justify-between gap-4">
                {/* Rank Badge */}
                <div className={`flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center font-bold text-sm ${
                  index === 0 ? 'bg-red-500 text-white' :
                  index === 1 ? 'bg-orange-500 text-white' :
                  index === 2 ? 'bg-yellow-500 text-white' :
                  'bg-gray-300 text-gray-700'
                }`}>
                  {index + 1}
                </div>

                {/* Question Content */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    {getDifficultyBadge(question.difficulty)}
                    <span className="text-xs text-gray-500">
                      {question.subjectName} • {question.topicName}
                    </span>
                  </div>
                  <p className="text-sm text-gray-900 line-clamp-2">
                    {question.questionContent || `Câu hỏi #${question.questionId}`}
                  </p>
                  
                  {/* Stats Row */}
                  <div className="flex items-center gap-4 mt-2 text-xs text-gray-500">
                    <span>Lượt trả lời: {question.totalAttempts || 0}</span>
                    <span>Đúng: {question.correctAttempts || 0}</span>
                    <span>Sai: {question.incorrectAttempts || 0}</span>
                  </div>

                  {/* Progress Bar */}
                  <div className="mt-2">
                    <div className="flex items-center justify-between text-xs mb-1">
                      <span className="text-gray-500">Tỷ lệ sai</span>
                      <span className={`font-semibold ${getPercentageColor(question.incorrectPercentage || 0)}`}>
                        {(question.incorrectPercentage || 0).toFixed(1)}%
                      </span>
                    </div>
                    <div className="w-full bg-gray-200 rounded-full h-2">
                      <div
                        className={`h-2 rounded-full transition-all ${getProgressBarColor(question.incorrectPercentage || 0)}`}
                        style={{ width: `${Math.min(question.incorrectPercentage || 0, 100)}%` }}
                      ></div>
                    </div>
                  </div>
                </div>

                {/* View Button */}
                {onViewQuestion && (
                  <button
                    onClick={() => onViewQuestion(question.questionId)}
                    className="flex-shrink-0 p-2 text-gray-400 hover:text-primary-600 hover:bg-primary-50 rounded-lg transition-colors"
                    title="Xem chi tiết"
                  >
                    <EyeIcon className="w-5 h-5" />
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Summary */}
      {questions.length > 0 && (
        <div className="mt-4 pt-4 border-t border-gray-200">
          <p className="text-sm text-gray-500 text-center">
            Hiển thị {questions.length} câu hỏi có tỷ lệ trả lời sai cao nhất
          </p>
        </div>
      )}
    </div>
  );
};

export default MostMissedQuestions;
