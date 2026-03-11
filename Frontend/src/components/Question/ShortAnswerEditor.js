/**
 * ShortAnswerEditor - Editor cho câu hỏi tự luận ngắn
 * Requirements: 2.1, 2.5
 * Validates:
 *   - Property 6: Lưu trữ đầy đủ thông tin câu tự luận
 *   - Property 9: Validation đáp án mẫu cho tự luận
 */
const ShortAnswerEditor = ({ 
  correctAnswer = '', 
  expectedAnswer = '',
  explanation = '',
  onCorrectAnswerChange, 
  onExpectedAnswerChange,
  onExplanationChange,
  errors = {},
  disabled = false 
}) => {
  return (
    <div className="space-y-4">
      {/* Expected Answer - for auto-grading */}
      <div className="space-y-2">
        <label className="block text-sm font-medium text-gray-700">
          Đáp số <span className="text-red-500">*</span>
        </label>
        <p className="text-xs text-gray-500">
          Nhập đáp số chính xác để hệ thống chấm tự động. Học sinh sẽ có ô riêng để nhập đáp số.
        </p>
        <input
          type="text"
          value={expectedAnswer}
          onChange={(e) => onExpectedAnswerChange(e.target.value)}
          placeholder="Ví dụ: 9, x=5, 25cm², ..."
          disabled={disabled}
          className={`
            w-full input-field
            ${errors.expectedAnswer ? 'border-red-300 focus:ring-red-500' : ''}
          `}
        />
        {errors.expectedAnswer && (
          <p className="text-sm text-red-600">{errors.expectedAnswer}</p>
        )}
      </div>

      {/* Correct Answer / Sample Solution */}
      <div className="space-y-2">
        <label className="block text-sm font-medium text-gray-700">
          Lời giải mẫu
        </label>
        <p className="text-xs text-gray-500">
          Nhập lời giải chi tiết để hiển thị cho học sinh sau khi làm bài (không dùng để chấm điểm)
        </p>
        <textarea
          value={correctAnswer}
          onChange={(e) => onCorrectAnswerChange(e.target.value)}
          placeholder="Nhập lời giải mẫu cho câu hỏi tự luận..."
          disabled={disabled}
          rows={4}
          className={`
            w-full input-field resize-none
            ${errors.correctAnswer ? 'border-red-300 focus:ring-red-500' : ''}
          `}
        />
        {errors.correctAnswer && (
          <p className="text-sm text-red-600">{errors.correctAnswer}</p>
        )}
      </div>

      {/* Explanation */}
      <div className="space-y-2">
        <label className="block text-sm font-medium text-gray-700">
          Giải thích chi tiết
        </label>
        <p className="text-xs text-gray-500">
          Giải thích cách giải, các bước lập luận để học sinh hiểu rõ hơn
        </p>
        <textarea
          value={explanation}
          onChange={(e) => onExplanationChange(e.target.value)}
          placeholder="Nhập giải thích chi tiết cho đáp án..."
          disabled={disabled}
          rows={4}
          className="w-full input-field resize-none"
        />
      </div>

      {/* Tips for grading */}
      <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
        <h4 className="text-sm font-medium text-blue-800 mb-2">
          💡 Hướng dẫn chấm điểm tự động
        </h4>
        <ul className="text-xs text-blue-700 space-y-1 list-disc list-inside">
          <li><strong>Đáp số:</strong> Hệ thống sẽ so sánh đáp số học sinh nhập với đáp số bạn cung cấp</li>
          <li>Đáp số không phân biệt chữ hoa/thường và khoảng trắng thừa</li>
          <li><strong>Lời giải mẫu:</strong> Chỉ để tham khảo, không dùng để chấm điểm</li>
          <li>Học sinh sẽ có 2 ô: một ô để trình bày lời giải, một ô để nhập đáp số</li>
        </ul>
      </div>
    </div>
  );
};

export default ShortAnswerEditor;
