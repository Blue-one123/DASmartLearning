import { 
  LightBulbIcon, 
  BeakerIcon, 
  CalculatorIcon,
  PhotoIcon,
  ListBulletIcon,
  NumberedListIcon
} from '@heroicons/react/24/outline';

/**
 * DetailedExplanation - Component chung hiển thị giải thích chi tiết
 * Requirements: 6.3, 7.3
 * Validates:
 *   - Property 27: Cấu trúc giải thích MCQ
 *   - Property 28: Hiển thị media trong giải thích
 *   - Property 32: Cấu trúc giải thích tự luận
 */
const DetailedExplanation = ({
  correctExplanation,
  reasoningSteps,
  keyPoints,
  examples,
  formulas,
  imageUrl,
  scoringRubric,
  className = ''
}) => {
  // Parse JSON strings if needed
  const parseJsonSafe = (value) => {
    if (!value) return null;
    if (Array.isArray(value)) return value;
    if (typeof value === 'string') {
      try {
        return JSON.parse(value);
      } catch {
        return value;
      }
    }
    return value;
  };

  const parsedKeyPoints = parseJsonSafe(keyPoints);
  const parsedReasoningSteps = parseJsonSafe(reasoningSteps);
  const parsedScoringRubric = parseJsonSafe(scoringRubric);

  const hasContent = correctExplanation || parsedKeyPoints || parsedReasoningSteps || 
                     examples || formulas || imageUrl || parsedScoringRubric;

  if (!hasContent) {
    return null;
  }

  return (
    <div className={`space-y-4 ${className}`}>
      {/* Correct Explanation */}
      {correctExplanation && (
        <div className="bg-green-50 rounded-lg p-4 border border-green-200">
          <div className="flex items-start gap-3">
            <LightBulbIcon className="w-5 h-5 text-green-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-green-800 mb-2">
                Giải thích
              </h4>
              <p className="text-green-900 whitespace-pre-wrap leading-relaxed">
                {correctExplanation}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Key Points */}
      {parsedKeyPoints && (
        <div className="bg-blue-50 rounded-lg p-4 border border-blue-200">
          <div className="flex items-start gap-3">
            <ListBulletIcon className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-blue-800 mb-2">
                Các ý chính
              </h4>
              {Array.isArray(parsedKeyPoints) ? (
                <ul className="space-y-2">
                  {parsedKeyPoints.map((point, index) => (
                    <li key={index} className="flex items-start gap-2 text-blue-900">
                      <span className="flex-shrink-0 w-5 h-5 flex items-center justify-center rounded-full bg-blue-200 text-xs font-medium">
                        {index + 1}
                      </span>
                      <span className="leading-relaxed">{point}</span>
                    </li>
                  ))}
                </ul>
              ) : (
                <p className="text-blue-900 whitespace-pre-wrap leading-relaxed">
                  {parsedKeyPoints}
                </p>
              )}
            </div>
          </div>
        </div>
      )}


      {/* Reasoning Steps */}
      {parsedReasoningSteps && (
        <div className="bg-purple-50 rounded-lg p-4 border border-purple-200">
          <div className="flex items-start gap-3">
            <NumberedListIcon className="w-5 h-5 text-purple-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-purple-800 mb-2">
                Các bước lập luận
              </h4>
              {Array.isArray(parsedReasoningSteps) ? (
                <ol className="space-y-2">
                  {parsedReasoningSteps.map((step, index) => (
                    <li key={index} className="flex items-start gap-2 text-purple-900">
                      <span className="flex-shrink-0 w-5 h-5 flex items-center justify-center rounded-full bg-purple-200 text-xs font-medium">
                        {index + 1}
                      </span>
                      <span className="leading-relaxed">{step}</span>
                    </li>
                  ))}
                </ol>
              ) : (
                <p className="text-purple-900 whitespace-pre-wrap leading-relaxed">
                  {parsedReasoningSteps}
                </p>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Examples */}
      {examples && (
        <div className="bg-yellow-50 rounded-lg p-4 border border-yellow-200">
          <div className="flex items-start gap-3">
            <BeakerIcon className="w-5 h-5 text-yellow-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-yellow-800 mb-2">
                Ví dụ minh họa
              </h4>
              <p className="text-yellow-900 whitespace-pre-wrap leading-relaxed">
                {examples}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Formulas */}
      {formulas && (
        <div className="bg-gray-50 rounded-lg p-4 border border-gray-200">
          <div className="flex items-start gap-3">
            <CalculatorIcon className="w-5 h-5 text-gray-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-gray-800 mb-2">
                Công thức
              </h4>
              <div className="bg-white rounded p-3 font-mono text-sm text-gray-900 whitespace-pre-wrap border border-gray-300">
                {formulas}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Image */}
      {imageUrl && (
        <div className="bg-gray-50 rounded-lg p-4 border border-gray-200">
          <div className="flex items-start gap-3">
            <PhotoIcon className="w-5 h-5 text-gray-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-gray-800 mb-2">
                Hình ảnh minh họa
              </h4>
              <img 
                src={imageUrl} 
                alt="Giải thích" 
                className="max-w-full max-h-80 rounded-lg border border-gray-300"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'flex';
                }}
              />
              <div className="hidden items-center gap-2 text-gray-500 p-4 bg-gray-100 rounded-lg">
                <PhotoIcon className="w-5 h-5" />
                <span>Không thể tải hình ảnh</span>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Scoring Rubric */}
      {parsedScoringRubric && (
        <div className="bg-orange-50 rounded-lg p-4 border border-orange-200">
          <div className="flex items-start gap-3">
            <ListBulletIcon className="w-5 h-5 text-orange-600 flex-shrink-0 mt-0.5" />
            <div className="flex-1">
              <h4 className="text-sm font-semibold text-orange-800 mb-2">
                Thang điểm chi tiết
              </h4>
              {Array.isArray(parsedScoringRubric) ? (
                <div className="space-y-2">
                  {parsedScoringRubric.map((item, index) => (
                    <div key={index} className="flex items-start gap-2 text-orange-900">
                      <span className="flex-shrink-0 font-semibold">
                        {item.points || item.score || 0} điểm:
                      </span>
                      <span className="leading-relaxed">
                        {item.description || item.criteria || item}
                      </span>
                    </div>
                  ))}
                </div>
              ) : typeof parsedScoringRubric === 'object' ? (
                <div className="space-y-2">
                  {Object.entries(parsedScoringRubric).map(([key, value], index) => (
                    <div key={index} className="flex items-start gap-2 text-orange-900">
                      <span className="flex-shrink-0 font-semibold">{key}:</span>
                      <span className="leading-relaxed">{value}</span>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-orange-900 whitespace-pre-wrap leading-relaxed">
                  {parsedScoringRubric}
                </p>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default DetailedExplanation;
