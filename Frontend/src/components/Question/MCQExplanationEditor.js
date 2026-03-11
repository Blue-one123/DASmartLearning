import { useState, useEffect } from 'react';
import { 
  CheckCircleIcon, 
  XCircleIcon,
  InformationCircleIcon 
} from '@heroicons/react/24/outline';
import ImageUploader from './ImageUploader';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * MCQExplanationEditor - Editor for MCQ detailed explanations
 * Requirements: 1.2
 * Validates:
 *   - Property 2: Lưu trữ giải thích cho từng đáp án
 *   - Property 27: Cấu trúc giải thích MCQ
 */
const MCQExplanationEditor = ({ 
  options = [],
  correctExplanation = '',
  incorrectExplanations = {},
  imageUrl = '',
  onCorrectExplanationChange,
  onIncorrectExplanationsChange,
  onImageUrlChange,
  disabled = false 
}) => {
  // Parse incorrectExplanations if it's a string
  const [explanations, setExplanations] = useState({});

  useEffect(() => {
    if (typeof incorrectExplanations === 'string') {
      try {
        setExplanations(JSON.parse(incorrectExplanations) || {});
      } catch {
        setExplanations({});
      }
    } else {
      setExplanations(incorrectExplanations || {});
    }
  }, [incorrectExplanations]);

  const handleExplanationChange = (optionIndex, value) => {
    const newExplanations = { ...explanations, [optionIndex]: value };
    setExplanations(newExplanations);
    onIncorrectExplanationsChange(JSON.stringify(newExplanations));
  };

  const getOptionLabel = (index) => {
    return String.fromCharCode(65 + index); // A, B, C, D, E, F
  };

  const correctOptions = options.filter(opt => opt.isCorrect);
  const incorrectOptions = options.filter(opt => !opt.isCorrect);

  return (
    <div className="space-y-6">
      {/* Info banner */}
      <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
        <div className="flex items-start gap-3">
          <InformationCircleIcon className="w-5 h-5 text-blue-500 flex-shrink-0 mt-0.5" />
          <div>
            <h4 className="text-sm font-medium text-blue-800">
              Giải thích chi tiết cho câu trắc nghiệm
            </h4>
            <p className="text-xs text-blue-600 mt-1">
              Giải thích tại sao đáp án đúng là đúng và tại sao các đáp án sai là sai. 
              Điều này giúp học sinh hiểu rõ hơn khi xem kết quả bài làm.
            </p>
          </div>
        </div>
      </div>

      {/* Correct answer explanation */}
      <div className="space-y-3">
        <div className="flex items-center gap-2">
          <CheckCircleIcon className="w-5 h-5 text-green-500" />
          <h4 className="text-sm font-semibold text-gray-900">
            Giải thích đáp án đúng
          </h4>
        </div>
        
        {correctOptions.length > 0 && (
          <div className="pl-7 space-y-2">
            <div className="flex flex-wrap gap-2 text-sm text-gray-600">
              <span>Đáp án đúng:</span>
              {correctOptions.map((opt, idx) => {
                const originalIndex = options.findIndex(o => o === opt);
                return (
                  <span 
                    key={idx}
                    className="px-2 py-0.5 bg-green-100 text-green-700 rounded font-medium"
                  >
                    {getOptionLabel(originalIndex)}
                  </span>
                );
              })}
            </div>
          </div>
        )}

        <textarea
          value={correctExplanation}
          onChange={(e) => onCorrectExplanationChange(e.target.value)}
          placeholder="Giải thích tại sao đáp án này là đúng. Bao gồm lý do, công thức, hoặc khái niệm liên quan..."
          disabled={disabled}
          rows={4}
          className="w-full input-field resize-none"
        />
      </div>

      {/* Incorrect answers explanations */}
      {incorrectOptions.length > 0 && (
        <div className="space-y-4">
          <div className="flex items-center gap-2">
            <XCircleIcon className="w-5 h-5 text-red-500" />
            <h4 className="text-sm font-semibold text-gray-900">
              Giải thích các đáp án sai
            </h4>
          </div>

          <div className="space-y-4">
            {incorrectOptions.map((option, idx) => {
              const originalIndex = options.findIndex(o => o === option);
              return (
                <div 
                  key={originalIndex}
                  className="p-4 bg-gray-50 rounded-lg border border-gray-200"
                >
                  <div className="flex items-start gap-3">
                    <div className="flex-shrink-0 w-8 h-8 rounded-full bg-red-100 text-red-600 flex items-center justify-center font-bold text-sm">
                      {getOptionLabel(originalIndex)}
                    </div>
                    <div className="flex-1 space-y-2">
                      <p className="text-sm text-gray-700 line-clamp-2">
                        {decodeHtmlEntities(option.content) || `Đáp án ${getOptionLabel(originalIndex)}`}
                      </p>
                      <textarea
                        value={explanations[originalIndex] || ''}
                        onChange={(e) => handleExplanationChange(originalIndex, e.target.value)}
                        placeholder={`Giải thích tại sao đáp án ${getOptionLabel(originalIndex)} là sai...`}
                        disabled={disabled}
                        rows={2}
                        className="w-full input-field resize-none text-sm"
                      />
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* Image for explanation */}
      <div className="pt-4 border-t border-gray-200">
        <ImageUploader
          imageUrl={imageUrl}
          onChange={onImageUrlChange}
          disabled={disabled}
          label="Hình ảnh minh họa cho giải thích"
        />
      </div>

      {/* Tips */}
      <div className="p-4 bg-amber-50 border border-amber-200 rounded-lg">
        <h4 className="text-sm font-medium text-amber-800 mb-2">
          💡 Gợi ý viết giải thích hiệu quả
        </h4>
        <ul className="text-xs text-amber-700 space-y-1 list-disc list-inside">
          <li>Giải thích ngắn gọn, dễ hiểu</li>
          <li>Nêu rõ lý do tại sao đáp án đúng là đúng</li>
          <li>Chỉ ra lỗi sai phổ biến trong các đáp án sai</li>
          <li>Có thể thêm công thức, ví dụ hoặc hình ảnh minh họa</li>
        </ul>
      </div>
    </div>
  );
};

export default MCQExplanationEditor;
