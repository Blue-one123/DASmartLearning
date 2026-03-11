import { useState, useEffect } from 'react';
import { 
  PlusIcon, 
  TrashIcon,
  ScaleIcon,
  InformationCircleIcon
} from '@heroicons/react/24/outline';

/**
 * ScoringRubricEditor - Editor for scoring rubric (thang điểm chi tiết)
 * Requirements: 2.4
 * Validates:
 *   - Property 8: Lưu trữ rubric chấm điểm
 */
const ScoringRubricEditor = ({ 
  scoringRubric = [],
  totalPoints = 10,
  onChange,
  disabled = false 
}) => {
  // Parse JSON string if needed
  const [rubricItems, setRubricItems] = useState([]);

  useEffect(() => {
    if (typeof scoringRubric === 'string') {
      try {
        setRubricItems(JSON.parse(scoringRubric) || []);
      } catch {
        setRubricItems([]);
      }
    } else {
      setRubricItems(scoringRubric || []);
    }
  }, [scoringRubric]);

  const addRubricItem = () => {
    const newItems = [
      ...rubricItems, 
      { 
        criterion: '', 
        points: 0, 
        description: '' 
      }
    ];
    setRubricItems(newItems);
    onChange(JSON.stringify(newItems));
  };

  const updateRubricItem = (index, field, value) => {
    const newItems = [...rubricItems];
    newItems[index] = { 
      ...newItems[index], 
      [field]: field === 'points' ? parseFloat(value) || 0 : value 
    };
    setRubricItems(newItems);
    onChange(JSON.stringify(newItems));
  };

  const removeRubricItem = (index) => {
    const newItems = rubricItems.filter((_, i) => i !== index);
    setRubricItems(newItems);
    onChange(JSON.stringify(newItems));
  };

  // Calculate total allocated points
  const allocatedPoints = rubricItems.reduce((sum, item) => sum + (item.points || 0), 0);
  const remainingPoints = totalPoints - allocatedPoints;

  return (
    <div className="space-y-4">
      {/* Info banner */}
      <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
        <div className="flex items-start gap-3">
          <InformationCircleIcon className="w-5 h-5 text-blue-500 flex-shrink-0 mt-0.5" />
          <div>
            <h4 className="text-sm font-medium text-blue-800">
              Thang điểm chi tiết (Scoring Rubric)
            </h4>
            <p className="text-xs text-blue-600 mt-1">
              Định nghĩa các tiêu chí chấm điểm và phân bổ điểm cho từng phần của câu trả lời.
              Điều này giúp chấm bài nhất quán và học sinh hiểu rõ cách tính điểm.
            </p>
          </div>
        </div>
      </div>

      {/* Points summary */}
      <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
        <div className="flex items-center gap-2">
          <ScaleIcon className="w-5 h-5 text-gray-500" />
          <span className="text-sm font-medium text-gray-700">Tổng điểm câu hỏi:</span>
          <span className="text-lg font-bold text-primary-600">{totalPoints}</span>
        </div>
        <div className="text-sm">
          <span className="text-gray-500">Đã phân bổ: </span>
          <span className={`font-medium ${allocatedPoints > totalPoints ? 'text-red-600' : 'text-green-600'}`}>
            {allocatedPoints}
          </span>
          <span className="text-gray-500"> / {totalPoints}</span>
          {remainingPoints !== 0 && (
            <span className={`ml-2 ${remainingPoints < 0 ? 'text-red-600' : 'text-amber-600'}`}>
              ({remainingPoints > 0 ? `còn ${remainingPoints}` : `vượt ${Math.abs(remainingPoints)}`})
            </span>
          )}
        </div>
      </div>

      {/* Warning if points don't match */}
      {allocatedPoints !== totalPoints && rubricItems.length > 0 && (
        <div className={`p-3 rounded-lg border ${
          allocatedPoints > totalPoints 
            ? 'bg-red-50 border-red-200' 
            : 'bg-amber-50 border-amber-200'
        }`}>
          <p className={`text-sm ${
            allocatedPoints > totalPoints ? 'text-red-600' : 'text-amber-600'
          }`}>
            ⚠️ {allocatedPoints > totalPoints 
              ? `Tổng điểm phân bổ (${allocatedPoints}) vượt quá tổng điểm câu hỏi (${totalPoints})`
              : `Còn ${remainingPoints} điểm chưa được phân bổ`
            }
          </p>
        </div>
      )}

      {/* Rubric items */}
      <div className="space-y-3">
        {rubricItems.length === 0 ? (
          <div className="p-6 bg-gray-50 rounded-lg border border-dashed border-gray-300 text-center">
            <ScaleIcon className="w-10 h-10 text-gray-400 mx-auto mb-2" />
            <p className="text-sm text-gray-500 mb-3">
              Chưa có tiêu chí chấm điểm nào. Thêm tiêu chí để định nghĩa cách chấm bài.
            </p>
            <button
              type="button"
              onClick={addRubricItem}
              disabled={disabled}
              className={`
                inline-flex items-center gap-2 px-4 py-2 text-sm font-medium rounded-lg
                bg-primary-600 text-white hover:bg-primary-700 transition-colors
                ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
              `}
            >
              <PlusIcon className="w-4 h-4" />
              Thêm tiêu chí đầu tiên
            </button>
          </div>
        ) : (
          <>
            {rubricItems.map((item, index) => (
              <div 
                key={index}
                className="p-4 bg-white rounded-lg border border-gray-200 shadow-sm"
              >
                <div className="flex items-start gap-4">
                  {/* Index number */}
                  <div className="flex-shrink-0 w-8 h-8 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center font-bold text-sm">
                    {index + 1}
                  </div>

                  {/* Content */}
                  <div className="flex-1 space-y-3">
                    {/* Criterion name and points */}
                    <div className="flex items-start gap-3">
                      <div className="flex-1">
                        <label className="block text-xs text-gray-500 mb-1">
                          Tiêu chí
                        </label>
                        <input
                          type="text"
                          value={item.criterion || ''}
                          onChange={(e) => updateRubricItem(index, 'criterion', e.target.value)}
                          placeholder="Tên tiêu chí (VD: Trình bày rõ ràng)"
                          disabled={disabled}
                          className="w-full input-field text-sm"
                        />
                      </div>
                      <div className="w-24">
                        <label className="block text-xs text-gray-500 mb-1">
                          Điểm
                        </label>
                        <input
                          type="number"
                          min="0"
                          max={totalPoints}
                          step="0.5"
                          value={item.points || 0}
                          onChange={(e) => updateRubricItem(index, 'points', e.target.value)}
                          disabled={disabled}
                          className="w-full input-field text-sm text-center"
                        />
                      </div>
                    </div>

                    {/* Description */}
                    <div>
                      <label className="block text-xs text-gray-500 mb-1">
                        Mô tả chi tiết
                      </label>
                      <textarea
                        value={item.description || ''}
                        onChange={(e) => updateRubricItem(index, 'description', e.target.value)}
                        placeholder="Mô tả yêu cầu để đạt điểm tối đa cho tiêu chí này..."
                        disabled={disabled}
                        rows={2}
                        className="w-full input-field text-sm resize-none"
                      />
                    </div>
                  </div>

                  {/* Delete button */}
                  <button
                    type="button"
                    onClick={() => removeRubricItem(index)}
                    disabled={disabled}
                    className={`
                      p-2 rounded-lg text-red-500 hover:bg-red-50 transition-colors
                      ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
                    `}
                    title="Xóa tiêu chí"
                  >
                    <TrashIcon className="w-5 h-5" />
                  </button>
                </div>
              </div>
            ))}

            {/* Add more button */}
            <button
              type="button"
              onClick={addRubricItem}
              disabled={disabled}
              className={`
                w-full py-3 border-2 border-dashed border-gray-300 rounded-lg
                flex items-center justify-center gap-2 text-gray-500
                hover:border-primary-400 hover:text-primary-600 transition-colors
                ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
              `}
            >
              <PlusIcon className="w-5 h-5" />
              <span>Thêm tiêu chí chấm điểm</span>
            </button>
          </>
        )}
      </div>

      {/* Tips */}
      <div className="p-4 bg-amber-50 border border-amber-200 rounded-lg">
        <h4 className="text-sm font-medium text-amber-800 mb-2">
          💡 Gợi ý tạo rubric hiệu quả
        </h4>
        <ul className="text-xs text-amber-700 space-y-1 list-disc list-inside">
          <li>Chia nhỏ câu trả lời thành các phần có thể đánh giá riêng</li>
          <li>Mỗi tiêu chí nên rõ ràng và có thể đo lường được</li>
          <li>Tổng điểm các tiêu chí nên bằng tổng điểm câu hỏi</li>
          <li>Mô tả chi tiết giúp chấm bài nhất quán hơn</li>
        </ul>
      </div>
    </div>
  );
};

export default ScoringRubricEditor;
