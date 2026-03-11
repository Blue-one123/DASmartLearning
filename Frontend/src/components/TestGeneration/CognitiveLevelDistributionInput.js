import { useState, useEffect } from 'react';
import { 
  LightBulbIcon, 
  BookOpenIcon, 
  CogIcon, 
  AcademicCapIcon 
} from '@heroicons/react/24/outline';

/**
 * CognitiveLevelDistributionInput - Component nhập phân bổ mức độ tư duy
 * Requirements: 9.1
 * Validates: Property 42 - Đảm bảo phân bổ đúng tỷ lệ
 */
const CognitiveLevelDistributionInput = ({ 
  distribution, 
  onChange, 
  disabled = false,
  error 
}) => {
  const cognitiveLevels = [
    {
      key: 'REMEMBER',
      label: 'Nhận biết',
      description: 'Ghi nhớ, nhận diện',
      icon: LightBulbIcon,
      color: 'blue',
    },
    {
      key: 'UNDERSTAND',
      label: 'Thông hiểu',
      description: 'Hiểu và giải thích',
      icon: BookOpenIcon,
      color: 'green',
    },
    {
      key: 'APPLY',
      label: 'Vận dụng',
      description: 'Áp dụng kiến thức',
      icon: CogIcon,
      color: 'yellow',
    },
    {
      key: 'ANALYZE',
      label: 'Vận dụng cao',
      description: 'Phân tích, đánh giá',
      icon: AcademicCapIcon,
      color: 'purple',
    },
  ];

  const [values, setValues] = useState({
    REMEMBER: distribution.REMEMBER || 0,
    UNDERSTAND: distribution.UNDERSTAND || 0,
    APPLY: distribution.APPLY || 0,
    ANALYZE: distribution.ANALYZE || 0,
  });

  // Update local state when distribution prop changes
  useEffect(() => {
    setValues({
      REMEMBER: distribution.REMEMBER || 0,
      UNDERSTAND: distribution.UNDERSTAND || 0,
      APPLY: distribution.APPLY || 0,
      ANALYZE: distribution.ANALYZE || 0,
    });
  }, [distribution]);

  const handleChange = (key, value) => {
    const numValue = parseInt(value) || 0;
    const newValues = { ...values, [key]: numValue };
    setValues(newValues);
    onChange(newValues);
  };

  const handleSliderChange = (key, value) => {
    const numValue = parseInt(value) || 0;
    const newValues = { ...values, [key]: numValue };
    
    // Auto-adjust other values to maintain 100% total
    const otherKeys = cognitiveLevels.map(c => c.key).filter(k => k !== key);
    const currentTotal = numValue;
    const remainingTotal = 100 - currentTotal;
    
    if (remainingTotal >= 0) {
      // Distribute remaining percentage proportionally
      const otherTotal = otherKeys.reduce((sum, k) => sum + values[k], 0);
      
      if (otherTotal > 0) {
        otherKeys.forEach(k => {
          const proportion = values[k] / otherTotal;
          newValues[k] = Math.round(proportion * remainingTotal);
        });
      } else {
        // If other values are 0, distribute evenly
        const perKey = Math.floor(remainingTotal / otherKeys.length);
        otherKeys.forEach((k, idx) => {
          newValues[k] = idx === 0 ? remainingTotal - perKey * (otherKeys.length - 1) : perKey;
        });
      }
    }
    
    setValues(newValues);
    onChange(newValues);
  };

  const total = Object.values(values).reduce((sum, val) => sum + val, 0);
  const isValid = total === 100;

  const colorClasses = {
    blue: {
      bg: 'bg-blue-100',
      text: 'text-blue-700',
      border: 'border-blue-300',
      slider: 'accent-blue-600',
      solid: '#3b82f6',
    },
    green: {
      bg: 'bg-green-100',
      text: 'text-green-700',
      border: 'border-green-300',
      slider: 'accent-green-600',
      solid: '#10b981',
    },
    yellow: {
      bg: 'bg-yellow-100',
      text: 'text-yellow-700',
      border: 'border-yellow-300',
      slider: 'accent-yellow-600',
      solid: '#f59e0b',
    },
    purple: {
      bg: 'bg-purple-100',
      text: 'text-purple-700',
      border: 'border-purple-300',
      slider: 'accent-purple-600',
      solid: '#a855f7',
    },
  };

  return (
    <div className="space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <AcademicCapIcon className="w-5 h-5 text-gray-500" />
          <h4 className="font-medium text-gray-900">Phân bổ mức độ tư duy (Bloom)</h4>
        </div>
        <div className={`
          px-3 py-1 rounded-full text-sm font-medium
          ${isValid ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}
        `}>
          Tổng: {total}%
        </div>
      </div>

      {/* Distribution Inputs */}
      <div className="space-y-4">
        {cognitiveLevels.map((level) => {
          const Icon = level.icon;
          const colors = colorClasses[level.color];
          const value = values[level.key];
          
          return (
            <div key={level.key} className="space-y-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <div className={`p-1 rounded ${colors.bg}`}>
                    <Icon className={`w-4 h-4 ${colors.text}`} />
                  </div>
                  <label className="text-sm font-medium text-gray-700">
                    {level.label}
                  </label>
                  <span className="text-xs text-gray-500">
                    ({level.description})
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <input
                    type="number"
                    min="0"
                    max="100"
                    value={value}
                    onChange={(e) => handleChange(level.key, e.target.value)}
                    disabled={disabled}
                    className={`
                      w-16 px-2 py-1 text-sm text-center border rounded
                      focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none
                      ${colors.border}
                    `}
                  />
                  <span className="text-sm font-medium text-gray-600">%</span>
                </div>
              </div>
              
              {/* Slider */}
              <input
                type="range"
                min="0"
                max="100"
                value={value}
                onChange={(e) => handleSliderChange(level.key, e.target.value)}
                disabled={disabled}
                className={`w-full h-2 rounded-lg appearance-none cursor-pointer ${colors.slider}`}
                style={{
                  background: `linear-gradient(to right, 
                    ${colors.solid} 0%, 
                    ${colors.solid} ${value}%, 
                    #e5e7eb ${value}%, 
                    #e5e7eb 100%)`
                }}
              />
            </div>
          );
        })}
      </div>

      {/* Visual Bar */}
      <div className="space-y-2">
        <div className="flex h-8 rounded-lg overflow-hidden border border-gray-200">
          {cognitiveLevels.map((level) => {
            const colors = colorClasses[level.color];
            const value = values[level.key];
            
            if (value === 0) return null;
            
            return (
              <div
                key={level.key}
                className={`${colors.bg} flex items-center justify-center transition-all`}
                style={{ width: `${value}%` }}
              >
                {value >= 10 && (
                  <span className={`text-xs font-medium ${colors.text}`}>
                    {value}%
                  </span>
                )}
              </div>
            );
          })}
        </div>
        
        {/* Legend */}
        <div className="flex items-center justify-center gap-3 text-xs flex-wrap">
          {cognitiveLevels.map((level) => {
            const Icon = level.icon;
            const colors = colorClasses[level.color];
            return (
              <div key={level.key} className="flex items-center gap-1">
                <div className={`p-0.5 rounded ${colors.bg}`}>
                  <Icon className={`w-3 h-3 ${colors.text}`} />
                </div>
                <span className="text-gray-600">{level.label}</span>
              </div>
            );
          })}
        </div>
      </div>

      {/* Error Message */}
      {error && (
        <p className="text-sm text-red-600">{error}</p>
      )}

      {/* Helper Text */}
      {!isValid && !error && (
        <p className="text-sm text-gray-600">
          Điều chỉnh các giá trị để tổng bằng 100%
        </p>
      )}
    </div>
  );
};

export default CognitiveLevelDistributionInput;
