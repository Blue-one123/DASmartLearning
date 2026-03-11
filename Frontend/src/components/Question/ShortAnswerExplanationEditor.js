import { useState, useEffect } from 'react';
import { 
  PlusIcon, 
  TrashIcon,
  LightBulbIcon,
  ListBulletIcon,
  BeakerIcon,
  CalculatorIcon,
  InformationCircleIcon
} from '@heroicons/react/24/outline';
import ImageUploader from './ImageUploader';

/**
 * ShortAnswerExplanationEditor - Editor for short answer detailed explanations
 * Requirements: 2.2
 * Validates:
 *   - Property 7: Lưu trữ cấu trúc đáp án chi tiết cho tự luận
 *   - Property 32: Cấu trúc giải thích tự luận
 */
const ShortAnswerExplanationEditor = ({ 
  keyPoints = [],
  reasoningSteps = [],
  examples = '',
  formulas = '',
  imageUrl = '',
  onKeyPointsChange,
  onReasoningStepsChange,
  onExamplesChange,
  onFormulasChange,
  onImageUrlChange,
  disabled = false 
}) => {
  // Parse JSON strings if needed
  const [points, setPoints] = useState([]);
  const [steps, setSteps] = useState([]);

  useEffect(() => {
    if (typeof keyPoints === 'string') {
      try {
        setPoints(JSON.parse(keyPoints) || []);
      } catch {
        setPoints([]);
      }
    } else {
      setPoints(keyPoints || []);
    }
  }, [keyPoints]);

  useEffect(() => {
    if (typeof reasoningSteps === 'string') {
      try {
        setSteps(JSON.parse(reasoningSteps) || []);
      } catch {
        setSteps([]);
      }
    } else {
      setSteps(reasoningSteps || []);
    }
  }, [reasoningSteps]);

  // Key Points handlers
  const addKeyPoint = () => {
    const newPoints = [...points, ''];
    setPoints(newPoints);
    onKeyPointsChange(JSON.stringify(newPoints));
  };

  const updateKeyPoint = (index, value) => {
    const newPoints = [...points];
    newPoints[index] = value;
    setPoints(newPoints);
    onKeyPointsChange(JSON.stringify(newPoints));
  };

  const removeKeyPoint = (index) => {
    const newPoints = points.filter((_, i) => i !== index);
    setPoints(newPoints);
    onKeyPointsChange(JSON.stringify(newPoints));
  };

  // Reasoning Steps handlers
  const addReasoningStep = () => {
    const newSteps = [...steps, ''];
    setSteps(newSteps);
    onReasoningStepsChange(JSON.stringify(newSteps));
  };

  const updateReasoningStep = (index, value) => {
    const newSteps = [...steps];
    newSteps[index] = value;
    setSteps(newSteps);
    onReasoningStepsChange(JSON.stringify(newSteps));
  };

  const removeReasoningStep = (index) => {
    const newSteps = steps.filter((_, i) => i !== index);
    setSteps(newSteps);
    onReasoningStepsChange(JSON.stringify(newSteps));
  };

  return (
    <div className="space-y-6">
      {/* Info banner */}
      <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
        <div className="flex items-start gap-3">
          <InformationCircleIcon className="w-5 h-5 text-blue-500 flex-shrink-0 mt-0.5" />
          <div>
            <h4 className="text-sm font-medium text-blue-800">
              Giải thích chi tiết cho câu tự luận
            </h4>
            <p className="text-xs text-blue-600 mt-1">
              Cung cấp các ý chính, bước lập luận, ví dụ và công thức để giúp học sinh 
              hiểu rõ cách giải và học từ bài làm của mình.
            </p>
          </div>
        </div>
      </div>

      {/* Key Points Section */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <LightBulbIcon className="w-5 h-5 text-yellow-500" />
            <h4 className="text-sm font-semibold text-gray-900">
              Các ý chính (Key Points)
            </h4>
          </div>
          <button
            type="button"
            onClick={addKeyPoint}
            disabled={disabled}
            className={`
              flex items-center gap-1 px-3 py-1.5 text-sm font-medium rounded-lg
              bg-yellow-100 text-yellow-700 hover:bg-yellow-200 transition-colors
              ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
            `}
          >
            <PlusIcon className="w-4 h-4" />
            Thêm ý chính
          </button>
        </div>

        <p className="text-xs text-gray-500">
          Liệt kê các ý chính cần có trong câu trả lời. Hệ thống sẽ dùng để chấm tự động.
        </p>

        {points.length === 0 ? (
          <div className="p-4 bg-gray-50 rounded-lg border border-dashed border-gray-300 text-center">
            <p className="text-sm text-gray-500">Chưa có ý chính nào. Nhấn "Thêm ý chính" để bắt đầu.</p>
          </div>
        ) : (
          <div className="space-y-2">
            {points.map((point, index) => (
              <div key={index} className="flex items-start gap-2">
                <span className="flex-shrink-0 w-6 h-6 rounded-full bg-yellow-100 text-yellow-700 flex items-center justify-center text-xs font-medium mt-1">
                  {index + 1}
                </span>
                <input
                  type="text"
                  value={point}
                  onChange={(e) => updateKeyPoint(index, e.target.value)}
                  placeholder={`Ý chính ${index + 1}...`}
                  disabled={disabled}
                  className="flex-1 input-field text-sm"
                />
                <button
                  type="button"
                  onClick={() => removeKeyPoint(index)}
                  disabled={disabled}
                  className={`
                    p-2 rounded-lg text-red-500 hover:bg-red-50 transition-colors
                    ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
                  `}
                >
                  <TrashIcon className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Reasoning Steps Section */}
      <div className="space-y-3 pt-4 border-t border-gray-200">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <ListBulletIcon className="w-5 h-5 text-blue-500" />
            <h4 className="text-sm font-semibold text-gray-900">
              Các bước lập luận (Reasoning Steps)
            </h4>
          </div>
          <button
            type="button"
            onClick={addReasoningStep}
            disabled={disabled}
            className={`
              flex items-center gap-1 px-3 py-1.5 text-sm font-medium rounded-lg
              bg-blue-100 text-blue-700 hover:bg-blue-200 transition-colors
              ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
            `}
          >
            <PlusIcon className="w-4 h-4" />
            Thêm bước
          </button>
        </div>

        <p className="text-xs text-gray-500">
          Mô tả các bước giải chi tiết để học sinh hiểu cách tiếp cận bài toán.
        </p>

        {steps.length === 0 ? (
          <div className="p-4 bg-gray-50 rounded-lg border border-dashed border-gray-300 text-center">
            <p className="text-sm text-gray-500">Chưa có bước lập luận nào. Nhấn "Thêm bước" để bắt đầu.</p>
          </div>
        ) : (
          <div className="space-y-2">
            {steps.map((step, index) => (
              <div key={index} className="flex items-start gap-2">
                <span className="flex-shrink-0 w-6 h-6 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center text-xs font-medium mt-1">
                  {index + 1}
                </span>
                <textarea
                  value={step}
                  onChange={(e) => updateReasoningStep(index, e.target.value)}
                  placeholder={`Bước ${index + 1}: Mô tả chi tiết...`}
                  disabled={disabled}
                  rows={2}
                  className="flex-1 input-field text-sm resize-none"
                />
                <button
                  type="button"
                  onClick={() => removeReasoningStep(index)}
                  disabled={disabled}
                  className={`
                    p-2 rounded-lg text-red-500 hover:bg-red-50 transition-colors
                    ${disabled ? 'opacity-50 cursor-not-allowed' : ''}
                  `}
                >
                  <TrashIcon className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Examples Section */}
      <div className="space-y-3 pt-4 border-t border-gray-200">
        <div className="flex items-center gap-2">
          <BeakerIcon className="w-5 h-5 text-purple-500" />
          <h4 className="text-sm font-semibold text-gray-900">
            Ví dụ minh họa
          </h4>
        </div>
        <textarea
          value={examples}
          onChange={(e) => onExamplesChange(e.target.value)}
          placeholder="Thêm ví dụ minh họa để giúp học sinh hiểu rõ hơn..."
          disabled={disabled}
          rows={3}
          className="w-full input-field resize-none"
        />
      </div>

      {/* Formulas Section */}
      <div className="space-y-3 pt-4 border-t border-gray-200">
        <div className="flex items-center gap-2">
          <CalculatorIcon className="w-5 h-5 text-green-500" />
          <h4 className="text-sm font-semibold text-gray-900">
            Công thức liên quan
          </h4>
        </div>
        <textarea
          value={formulas}
          onChange={(e) => onFormulasChange(e.target.value)}
          placeholder="Nhập các công thức liên quan (có thể dùng LaTeX)..."
          disabled={disabled}
          rows={3}
          className="w-full input-field resize-none font-mono text-sm"
        />
        <p className="text-xs text-gray-500">
          Gợi ý: Có thể sử dụng cú pháp LaTeX cho công thức toán học, ví dụ: $x = \frac{"{-b \\pm \\sqrt{b^2-4ac}}{2a}"}$
        </p>
      </div>

      {/* Image for explanation */}
      <div className="pt-4 border-t border-gray-200">
        <ImageUploader
          imageUrl={imageUrl}
          onChange={onImageUrlChange}
          disabled={disabled}
          label="Hình ảnh minh họa cho giải thích"
        />
      </div>
    </div>
  );
};

export default ShortAnswerExplanationEditor;
