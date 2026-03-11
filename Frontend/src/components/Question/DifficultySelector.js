/**
 * DifficultySelector - Component để chọn độ khó câu hỏi
 * Requirements: 3.3
 * Validates: Property 12 - Validation độ khó (chỉ chấp nhận EASY, MEDIUM, HARD)
 */
const DifficultySelector = ({ value, onChange, error, disabled = false }) => {
  const difficulties = [
    {
      value: 'EASY',
      label: 'Dễ',
      color: 'green',
      description: 'Câu hỏi cơ bản, dễ hiểu',
    },
    {
      value: 'MEDIUM',
      label: 'Trung bình',
      color: 'yellow',
      description: 'Câu hỏi yêu cầu suy nghĩ',
    },
    {
      value: 'HARD',
      label: 'Khó',
      color: 'red',
      description: 'Câu hỏi nâng cao, phức tạp',
    },
  ];

  const colorClasses = {
    green: {
      selected: 'border-green-500 bg-green-50 ring-2 ring-green-200',
      badge: 'bg-green-100 text-green-700',
      dot: 'bg-green-500',
    },
    yellow: {
      selected: 'border-yellow-500 bg-yellow-50 ring-2 ring-yellow-200',
      badge: 'bg-yellow-100 text-yellow-700',
      dot: 'bg-yellow-500',
    },
    red: {
      selected: 'border-red-500 bg-red-50 ring-2 ring-red-200',
      badge: 'bg-red-100 text-red-700',
      dot: 'bg-red-500',
    },
  };

  return (
    <div className="space-y-2">
      <label className="block text-sm font-medium text-gray-700">
        Độ khó <span className="text-red-500">*</span>
      </label>
      <div className="grid grid-cols-3 gap-3">
        {difficulties.map((diff) => {
          const isSelected = value === diff.value;
          const colors = colorClasses[diff.color];
          
          return (
            <button
              key={diff.value}
              type="button"
              onClick={() => !disabled && onChange(diff.value)}
              disabled={disabled}
              className={`
                relative flex flex-col items-center p-3 rounded-lg border-2 transition-all
                ${isSelected ? colors.selected : 'border-gray-200 hover:border-gray-300 bg-white'}
                ${disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
              `}
            >
              <div className={`w-3 h-3 rounded-full mb-2 ${colors.dot}`} />
              <span className={`font-medium text-sm ${isSelected ? colors.badge.split(' ')[1] : 'text-gray-700'}`}>
                {diff.label}
              </span>
              <span className="text-xs text-gray-500 mt-1 text-center hidden md:block">
                {diff.description}
              </span>
            </button>
          );
        })}
      </div>
      {error && (
        <p className="text-sm text-red-600 mt-1">{error}</p>
      )}
    </div>
  );
};

export default DifficultySelector;
