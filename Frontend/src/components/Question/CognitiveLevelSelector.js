import { 
  LightBulbIcon, 
  BookOpenIcon, 
  CogIcon, 
  AcademicCapIcon 
} from '@heroicons/react/24/outline';

/**
 * CognitiveLevelSelector - Component để chọn mức độ tư duy Bloom
 * Requirements: 3.4
 * Validates: Property 13 - Validation mức độ tư duy Bloom (REMEMBER, UNDERSTAND, APPLY, ANALYZE)
 */
const CognitiveLevelSelector = ({ value, onChange, error, disabled = false }) => {
  const cognitiveLevels = [
    {
      value: 'REMEMBER',
      label: 'Nhận biết',
      description: 'Ghi nhớ, nhận diện thông tin',
      icon: LightBulbIcon,
      color: 'blue',
    },
    {
      value: 'UNDERSTAND',
      label: 'Thông hiểu',
      description: 'Hiểu và giải thích ý nghĩa',
      icon: BookOpenIcon,
      color: 'green',
    },
    {
      value: 'APPLY',
      label: 'Vận dụng',
      description: 'Áp dụng kiến thức vào tình huống',
      icon: CogIcon,
      color: 'yellow',
    },
    {
      value: 'ANALYZE',
      label: 'Vận dụng cao',
      description: 'Phân tích, đánh giá, sáng tạo',
      icon: AcademicCapIcon,
      color: 'purple',
    },
  ];

  const colorClasses = {
    blue: {
      selected: 'border-blue-500 bg-blue-50 ring-2 ring-blue-200',
      icon: 'text-blue-600',
      iconBg: 'bg-blue-100',
    },
    green: {
      selected: 'border-green-500 bg-green-50 ring-2 ring-green-200',
      icon: 'text-green-600',
      iconBg: 'bg-green-100',
    },
    yellow: {
      selected: 'border-yellow-500 bg-yellow-50 ring-2 ring-yellow-200',
      icon: 'text-yellow-600',
      iconBg: 'bg-yellow-100',
    },
    purple: {
      selected: 'border-purple-500 bg-purple-50 ring-2 ring-purple-200',
      icon: 'text-purple-600',
      iconBg: 'bg-purple-100',
    },
  };

  return (
    <div className="space-y-2">
      <label className="block text-sm font-medium text-gray-700">
        Mức độ tư duy (Bloom) <span className="text-red-500">*</span>
      </label>
      <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
        {cognitiveLevels.map((level) => {
          const Icon = level.icon;
          const isSelected = value === level.value;
          const colors = colorClasses[level.color];
          
          return (
            <button
              key={level.value}
              type="button"
              onClick={() => !disabled && onChange(level.value)}
              disabled={disabled}
              className={`
                relative flex flex-col items-center p-3 rounded-lg border-2 transition-all
                ${isSelected ? colors.selected : 'border-gray-200 hover:border-gray-300 bg-white'}
                ${disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
              `}
            >
              <div className={`p-2 rounded-lg mb-2 ${isSelected ? colors.iconBg : 'bg-gray-100'}`}>
                <Icon className={`w-5 h-5 ${isSelected ? colors.icon : 'text-gray-500'}`} />
              </div>
              <span className={`font-medium text-sm text-center ${isSelected ? colors.icon : 'text-gray-700'}`}>
                {level.label}
              </span>
              <span className="text-xs text-gray-500 mt-1 text-center hidden lg:block">
                {level.description}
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

export default CognitiveLevelSelector;
