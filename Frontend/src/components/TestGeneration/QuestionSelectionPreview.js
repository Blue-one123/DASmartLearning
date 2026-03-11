import { 
  CheckCircleIcon, 
  ExclamationTriangleIcon,
  InformationCircleIcon,
  ChartBarIcon,
  AcademicCapIcon
} from '@heroicons/react/24/outline';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * QuestionSelectionPreview - Component xem trước câu hỏi được chọn
 * Requirements: 9.2
 * Validates: Property 41 - Truy xuất câu hỏi theo tiêu chí
 */
const QuestionSelectionPreview = ({ result, loading = false }) => {
  if (loading) {
    return (
      <div className="bg-white rounded-lg border border-gray-200 p-8">
        <div className="flex flex-col items-center justify-center space-y-4">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
          <p className="text-gray-600">Đang kiểm tra câu hỏi...</p>
        </div>
      </div>
    );
  }

  if (!result) {
    return null;
  }

  const { 
    success, 
    message, 
    selectedQuestions,
    totalQuestionsRequested,
    totalQuestionsSelected,
    actualDifficultyDistribution,
    actualCognitiveLevelDistribution,
    totalAvailableQuestions,
    availableByDifficulty,
    availableByCognitiveLevel,
    suggestions
  } = result;

  // Ensure we have safe defaults for null/undefined values
  const safeSelectedQuestions = selectedQuestions || [];
  const safeActualDifficultyDistribution = actualDifficultyDistribution || {};
  const safeActualCognitiveLevelDistribution = actualCognitiveLevelDistribution || {};
  const safeAvailableByDifficulty = availableByDifficulty || {};
  const safeAvailableByCognitiveLevel = availableByCognitiveLevel || {};
  const safeSuggestions = suggestions || [];

  const difficultyLabels = {
    EASY: 'Dễ',
    MEDIUM: 'Trung bình',
    HARD: 'Khó'
  };

  const cognitiveLevelLabels = {
    REMEMBER: 'Nhận biết',
    UNDERSTAND: 'Thông hiểu',
    APPLY: 'Vận dụng',
    ANALYZE: 'Vận dụng cao'
  };

  const difficultyColors = {
    EASY: 'bg-green-100 text-green-700',
    MEDIUM: 'bg-yellow-100 text-yellow-700',
    HARD: 'bg-red-100 text-red-700'
  };

  const cognitiveLevelColors = {
    REMEMBER: 'bg-blue-100 text-blue-700',
    UNDERSTAND: 'bg-green-100 text-green-700',
    APPLY: 'bg-yellow-100 text-yellow-700',
    ANALYZE: 'bg-purple-100 text-purple-700'
  };

  return (
    <div className="space-y-6">
      {/* Status Header */}
      <div className={`
        flex items-start gap-3 p-4 rounded-lg border
        ${success 
          ? 'bg-green-50 border-green-200' 
          : 'bg-yellow-50 border-yellow-200'
        }
      `}>
        {success ? (
          <CheckCircleIcon className="w-6 h-6 text-green-600 flex-shrink-0" />
        ) : (
          <ExclamationTriangleIcon className="w-6 h-6 text-yellow-600 flex-shrink-0" />
        )}
        <div className="flex-1">
          <h3 className={`font-semibold ${success ? 'text-green-900' : 'text-yellow-900'}`}>
            {message}
          </h3>
          <p className={`text-sm mt-1 ${success ? 'text-green-700' : 'text-yellow-700'}`}>
            Tìm thấy {totalQuestionsSelected || 0} / {totalQuestionsRequested || 0} câu hỏi
            {totalAvailableQuestions !== undefined && (
              <> (Tổng có sẵn: {totalAvailableQuestions} câu hỏi)</>
            )}
          </p>
        </div>
      </div>

      {/* Statistics Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {/* Difficulty Distribution */}
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-2 mb-4">
            <ChartBarIcon className="w-5 h-5 text-gray-500" />
            <h4 className="font-semibold text-gray-900">Phân bổ độ khó</h4>
          </div>
          
          <div className="space-y-3">
            {Object.entries(difficultyLabels).map(([key, label]) => {
              const actual = safeActualDifficultyDistribution[key] || 0;
              const available = safeAvailableByDifficulty[key] || 0;
              
              return (
                <div key={key} className="space-y-1">
                  <div className="flex items-center justify-between text-sm">
                    <span className="font-medium text-gray-700">{label}</span>
                    <div className="flex items-center gap-2">
                      <span className={`px-2 py-0.5 rounded text-xs font-medium ${difficultyColors[key]}`}>
                        {actual}%
                      </span>
                      <span className="text-xs text-gray-500">
                        ({available} có sẵn)
                      </span>
                    </div>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-2">
                    <div
                      className={`h-2 rounded-full transition-all ${
                        key === 'EASY' ? 'bg-green-500' :
                        key === 'MEDIUM' ? 'bg-yellow-500' :
                        'bg-red-500'
                      }`}
                      style={{ width: `${actual}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* Cognitive Level Distribution */}
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-2 mb-4">
            <AcademicCapIcon className="w-5 h-5 text-gray-500" />
            <h4 className="font-semibold text-gray-900">Phân bổ mức độ tư duy</h4>
          </div>
          
          <div className="space-y-3">
            {Object.entries(cognitiveLevelLabels).map(([key, label]) => {
              const actual = safeActualCognitiveLevelDistribution[key] || 0;
              const available = safeAvailableByCognitiveLevel[key] || 0;
              
              return (
                <div key={key} className="space-y-1">
                  <div className="flex items-center justify-between text-sm">
                    <span className="font-medium text-gray-700">{label}</span>
                    <div className="flex items-center gap-2">
                      <span className={`px-2 py-0.5 rounded text-xs font-medium ${cognitiveLevelColors[key]}`}>
                        {actual}%
                      </span>
                      <span className="text-xs text-gray-500">
                        ({available} có sẵn)
                      </span>
                    </div>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-2">
                    <div
                      className={`h-2 rounded-full transition-all ${
                        key === 'REMEMBER' ? 'bg-blue-500' :
                        key === 'UNDERSTAND' ? 'bg-green-500' :
                        key === 'APPLY' ? 'bg-yellow-500' :
                        'bg-purple-500'
                      }`}
                      style={{ width: `${actual}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Suggestions */}
      {safeSuggestions.length > 0 && (
        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
          <div className="flex items-start gap-3">
            <InformationCircleIcon className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="font-semibold text-blue-900 mb-2">Đề xuất</h4>
              <ul className="space-y-1 text-sm text-blue-800">
                {safeSuggestions.map((suggestion, index) => (
                  <li key={index} className="flex items-start gap-2">
                    <span className="text-blue-600 mt-0.5">•</span>
                    <span>{suggestion}</span>
                  </li>
                ))}
              </ul>
            </div>
          </div>
        </div>
      )}

      {/* Selected Questions Preview */}
      {safeSelectedQuestions.length > 0 && (
        <div className="bg-white rounded-lg border border-gray-200">
          <div className="p-4 border-b border-gray-200">
            <h4 className="font-semibold text-gray-900">
              Danh sách câu hỏi được chọn ({safeSelectedQuestions.length})
            </h4>
          </div>
          
          <div className="divide-y divide-gray-200 max-h-96 overflow-y-auto">
            {safeSelectedQuestions.map((question, index) => (
              <div key={question.id} className="p-4 hover:bg-gray-50 transition-colors">
                <div className="flex items-start gap-3">
                  <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center text-sm font-medium">
                    {index + 1}
                  </span>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm text-gray-900 line-clamp-2">
                      {decodeHtmlEntities(question.contentPreview || question.content || '')}
                    </p>
                    <div className="flex items-center gap-2 mt-2 flex-wrap">
                      <span className="text-xs text-gray-500">
                        {question.subjectName}
                      </span>
                      {question.topicName && (
                        <>
                          <span className="text-gray-300">•</span>
                          <span className="text-xs text-gray-500">
                            {question.topicName}
                          </span>
                        </>
                      )}
                      <span className="text-gray-300">•</span>
                      <span className={`px-2 py-0.5 rounded text-xs font-medium ${
                        difficultyColors[question.difficulty] || 'bg-gray-100 text-gray-700'
                      }`}>
                        {difficultyLabels[question.difficulty] || question.difficulty}
                      </span>
                      <span className={`px-2 py-0.5 rounded text-xs font-medium ${
                        cognitiveLevelColors[question.cognitiveLevel] || 'bg-gray-100 text-gray-700'
                      }`}>
                        {cognitiveLevelLabels[question.cognitiveLevel] || question.cognitiveLevel}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

export default QuestionSelectionPreview;
