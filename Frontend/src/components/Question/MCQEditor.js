import { useState } from 'react';
import { 
  PlusIcon, 
  TrashIcon, 
  CheckCircleIcon,
  PhotoIcon 
} from '@heroicons/react/24/outline';

/**
 * MCQEditor - Editor cho câu hỏi trắc nghiệm
 * Requirements: 1.1, 1.4, 1.5
 * Validates: 
 *   - Property 1: Lưu trữ đầy đủ thông tin câu hỏi trắc nghiệm
 *   - Property 4: Đánh dấu câu hỏi multi-select
 *   - Property 5: Validation đáp án đúng cho MCQ
 */
const MCQEditor = ({ 
  options = [], 
  onChange, 
  isMultiSelect = false, 
  onMultiSelectChange,
  errors = {},
  disabled = false 
}) => {
  const MIN_OPTIONS = 4;
  const MAX_OPTIONS = 6;

  // Initialize with minimum options if empty
  const currentOptions = options.length > 0 ? options : Array(MIN_OPTIONS).fill(null).map((_, index) => ({
    content: '',
    isCorrect: false,
    explanation: '',
    imageUrl: '',
    order: index + 1,
  }));

  const handleOptionChange = (index, field, value) => {
    const newOptions = [...currentOptions];
    newOptions[index] = { ...newOptions[index], [field]: value };
    
    // If not multi-select and setting isCorrect to true, unset others
    if (field === 'isCorrect' && value === true && !isMultiSelect) {
      newOptions.forEach((opt, i) => {
        if (i !== index) {
          newOptions[i] = { ...newOptions[i], isCorrect: false };
        }
      });
    }
    
    onChange(newOptions);
  };

  const addOption = () => {
    if (currentOptions.length >= MAX_OPTIONS) return;
    
    const newOption = {
      content: '',
      isCorrect: false,
      explanation: '',
      imageUrl: '',
      order: currentOptions.length + 1,
    };
    onChange([...currentOptions, newOption]);
  };

  const removeOption = (index) => {
    if (currentOptions.length <= MIN_OPTIONS) return;
    
    const newOptions = currentOptions.filter((_, i) => i !== index);
    // Update order
    newOptions.forEach((opt, i) => {
      opt.order = i + 1;
    });
    onChange(newOptions);
  };

  const getOptionLabel = (index) => {
    return String.fromCharCode(65 + index); // A, B, C, D, E, F
  };

  const correctCount = currentOptions.filter(opt => opt.isCorrect).length;

  return (
    <div className="space-y-4">
      {/* Multi-select toggle */}
      <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
        <div>
          <label className="text-sm font-medium text-gray-700">
            Cho phép chọn nhiều đáp án
          </label>
          <p className="text-xs text-gray-500">
            Bật nếu câu hỏi có nhiều hơn một đáp án đúng
          </p>
        </div>
        <button
          type="button"
          onClick={() => !disabled && onMultiSelectChange(!isMultiSelect)}
          disabled={disabled}
          className={`
            relative inline-flex h-6 w-11 items-center rounded-full transition-colors
            ${isMultiSelect ? 'bg-primary-600' : 'bg-gray-300'}
            ${disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
          `}
        >
          <span
            className={`
              inline-block h-4 w-4 transform rounded-full bg-white transition-transform
              ${isMultiSelect ? 'translate-x-6' : 'translate-x-1'}
            `}
          />
        </button>
      </div>

      {/* Validation message */}
      {errors.options && (
        <div className="p-3 bg-red-50 border border-red-200 rounded-lg">
          <p className="text-sm text-red-600">{errors.options}</p>
        </div>
      )}

      {/* Correct answer count indicator */}
      <div className={`text-sm ${correctCount === 0 ? 'text-red-600' : 'text-green-600'}`}>
        {correctCount === 0 ? (
          <span>⚠️ Chưa chọn đáp án đúng. Vui lòng chọn ít nhất một đáp án đúng.</span>
        ) : (
          <span>✓ Đã chọn {correctCount} đáp án đúng</span>
        )}
      </div>

      {/* Options list */}
      <div className="space-y-3">
        {currentOptions.map((option, index) => (
          <div 
            key={index}
            className={`
              p-4 rounded-lg border-2 transition-all
              ${option.isCorrect 
                ? 'border-green-300 bg-green-50' 
                : 'border-gray-200 bg-white hover:border-gray-300'
              }
            `}
          >
            <div className="flex items-start gap-3">
              {/* Option label */}
              <div className={`
                flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center font-bold text-sm
                ${option.isCorrect 
                  ? 'bg-green-500 text-white' 
                  : 'bg-gray-200 text-gray-600'
                }
              `}>
                {getOptionLabel(index)}
              </div>

              {/* Option content */}
              <div className="flex-1 space-y-3">
                <div className="flex items-start gap-2">
                  <textarea
                    value={option.content}
                    onChange={(e) => handleOptionChange(index, 'content', e.target.value)}
                    placeholder={`Nhập nội dung đáp án ${getOptionLabel(index)}...`}
                    disabled={disabled}
                    rows={2}
                    className={`
                      flex-1 input-field resize-none
                      ${errors[`option_${index}`] ? 'border-red-300 focus:ring-red-500' : ''}
                    `}
                  />
                  
                  {/* Mark as correct button */}
                  <button
                    type="button"
                    onClick={() => handleOptionChange(index, 'isCorrect', !option.isCorrect)}
                    disabled={disabled}
                    title={option.isCorrect ? 'Bỏ đánh dấu đáp án đúng' : 'Đánh dấu là đáp án đúng'}
                    className={`
                      p-2 rounded-lg transition-colors
                      ${option.isCorrect 
                        ? 'bg-green-500 text-white hover:bg-green-600' 
                        : 'bg-gray-100 text-gray-500 hover:bg-gray-200'
                      }
                      ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
                    `}
                  >
                    <CheckCircleIcon className="w-5 h-5" />
                  </button>

                  {/* Remove option button */}
                  {currentOptions.length > MIN_OPTIONS && (
                    <button
                      type="button"
                      onClick={() => removeOption(index)}
                      disabled={disabled}
                      title="Xóa đáp án"
                      className={`
                        p-2 rounded-lg bg-red-100 text-red-600 hover:bg-red-200 transition-colors
                        ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
                      `}
                    >
                      <TrashIcon className="w-5 h-5" />
                    </button>
                  )}
                </div>

                {errors[`option_${index}`] && (
                  <p className="text-sm text-red-600">{errors[`option_${index}`]}</p>
                )}

                {/* Explanation for this option */}
                <div>
                  <label className="text-xs text-gray-500 mb-1 block">
                    Giải thích (tại sao đáp án này {option.isCorrect ? 'đúng' : 'sai'})
                  </label>
                  <textarea
                    value={option.explanation || ''}
                    onChange={(e) => handleOptionChange(index, 'explanation', e.target.value)}
                    placeholder={`Giải thích tại sao đáp án ${getOptionLabel(index)} ${option.isCorrect ? 'đúng' : 'sai'}...`}
                    disabled={disabled}
                    rows={2}
                    className="w-full input-field resize-none text-sm"
                  />
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Add option button */}
      {currentOptions.length < MAX_OPTIONS && (
        <button
          type="button"
          onClick={addOption}
          disabled={disabled}
          className={`
            w-full py-3 border-2 border-dashed border-gray-300 rounded-lg
            flex items-center justify-center gap-2 text-gray-500
            hover:border-primary-400 hover:text-primary-600 transition-colors
            ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
          `}
        >
          <PlusIcon className="w-5 h-5" />
          <span>Thêm đáp án ({currentOptions.length}/{MAX_OPTIONS})</span>
        </button>
      )}
    </div>
  );
};

export default MCQEditor;
