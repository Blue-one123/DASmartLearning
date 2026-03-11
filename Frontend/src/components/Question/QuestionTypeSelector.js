import { DocumentTextIcon, ListBulletIcon } from '@heroicons/react/24/outline';

/**
 * QuestionTypeSelector - Component để chọn loại câu hỏi
 * Requirements: 1.1, 2.1
 */
const QuestionTypeSelector = ({ value, onChange, disabled = false }) => {
  const questionTypes = [
    {
      value: 'MULTIPLE_CHOICE',
      label: 'Trắc nghiệm',
      description: 'Câu hỏi có nhiều lựa chọn (4-6 đáp án)',
      icon: ListBulletIcon,
    },
    {
      value: 'SHORT_ANSWER',
      label: 'Tự luận ngắn',
      description: 'Câu hỏi yêu cầu viết câu trả lời ngắn',
      icon: DocumentTextIcon,
    },
  ];

  return (
    <div className="space-y-2">
      <label className="block text-sm font-medium text-gray-700">
        Loại câu hỏi <span className="text-red-500">*</span>
      </label>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {questionTypes.map((type) => {
          const Icon = type.icon;
          const isSelected = value === type.value;
          
          return (
            <button
              key={type.value}
              type="button"
              onClick={() => !disabled && onChange(type.value)}
              disabled={disabled}
              className={`
                relative flex items-start p-4 rounded-lg border-2 transition-all
                ${isSelected 
                  ? 'border-primary-500 bg-primary-50 ring-2 ring-primary-200' 
                  : 'border-gray-200 hover:border-gray-300 bg-white'
                }
                ${disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
              `}
            >
              <div className={`
                flex-shrink-0 p-2 rounded-lg mr-3
                ${isSelected ? 'bg-primary-100' : 'bg-gray-100'}
              `}>
                <Icon className={`w-6 h-6 ${isSelected ? 'text-primary-600' : 'text-gray-500'}`} />
              </div>
              <div className="flex-1 text-left">
                <p className={`font-medium ${isSelected ? 'text-primary-700' : 'text-gray-900'}`}>
                  {type.label}
                </p>
                <p className="text-sm text-gray-500 mt-1">
                  {type.description}
                </p>
              </div>
              {isSelected && (
                <div className="absolute top-2 right-2">
                  <div className="w-5 h-5 bg-primary-500 rounded-full flex items-center justify-center">
                    <svg className="w-3 h-3 text-white" fill="currentColor" viewBox="0 0 20 20">
                      <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                    </svg>
                  </div>
                </div>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};

export default QuestionTypeSelector;
