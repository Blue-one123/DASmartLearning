import { useState, useEffect } from 'react';
import { ChartBarIcon } from '@heroicons/react/24/outline';

/**
 * DifficultyDistributionInput - Component nhập phân bổ độ khó
 * Requirements: 9.1
 * Validates: Property 42 - Đảm bảo phân bổ đúng tỷ lệ
 */
const DifficultyDistributionInput = ({ 
  distribution, 
  onChange, 
  disabled = false,
  error 
}) => {
  const difficulties = [
    {
      key: 'EASY',
      label: 'Dễ',
      color: 'green',
      description: 'Câu hỏi cơ bản',
    },
    {
      key: 'MEDIUM',
      label: 'Trung bình',
      color: 'yellow',
      description: 'Câu hỏi trung bình',
    },
    {
      key: 'HARD',
      label: 'Khó',
      color: 'red',
      description: 'Câu hỏi nâng cao',
    },
  ];

  const [values, setValues] = useState({
    EASY: distribution.EASY || 0,
    MEDIUM: distribution.MEDIUM || 0,
    HARD: distribution.HARD || 0,
  });

  // Update local state when distribution prop changes
  useEffect(() => {
    setValues({
      EASY: distribution.EASY || 0,
      MEDIUM: distribution.MEDIUM || 0,
      HARD: distribution.HARD || 0,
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
    const otherKeys = difficulties.map(d => d.key).filter(k => k !== key);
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
    green: {
      bg: 'bg-green-100',
      text: 'text-green-700',
      border: 'border-green-300',
      slider: 'accent-green-600',
    },
    yellow: {
      bg: 'bg-yellow-100',
      text: 'text-yellow-700',
      border: 'border-yellow-300',
      slider: 'accent-yellow-600',
    },
    red: {
      bg: 'bg-red-100',
      text: 'text-red-700',
      border: 'border-red-300',
      slider: 'accent-red-600',
    },
  };

  return (
    <div className="space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <ChartBarIcon className="w-5 h-5 text-gray-500" />
          <h4 className="font-medium text-gray-900">Phân bổ độ khó</h4>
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
        {difficulties.map((diff) => {
          const colors = colorClasses[diff.color];
          const value = values[diff.key];
          
          return (
            <div key={diff.key} className="space-y-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <div className={`w-3 h-3 rounded-full ${colors.bg}`} />
                  <label className="text-sm font-medium text-gray-700">
                    {diff.label}
                  </label>
                  <span className="text-xs text-gray-500">
                    ({diff.description})
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <input
                    type="number"
                    min="0"
                    max="100"
                    value={value}
                    onChange={(e) => handleChange(diff.key, e.target.value)}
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
                onChange={(e) => handleSliderChange(diff.key, e.target.value)}
                disabled={disabled}
                className={`w-full h-2 rounded-lg appearance-none cursor-pointer ${colors.slider}`}
                style={{
                  background: `linear-gradient(to right, 
                    ${diff.color === 'green' ? '#10b981' : diff.color === 'yellow' ? '#f59e0b' : '#ef4444'} 0%, 
                    ${diff.color === 'green' ? '#10b981' : diff.color === 'yellow' ? '#f59e0b' : '#ef4444'} ${value}%, 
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
          {difficulties.map((diff) => {
            const colors = colorClasses[diff.color];
            const value = values[diff.key];
            
            if (value === 0) return null;
            
            return (
              <div
                key={diff.key}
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
        <div className="flex items-center justify-center gap-4 text-xs">
          {difficulties.map((diff) => {
            const colors = colorClasses[diff.color];
            return (
              <div key={diff.key} className="flex items-center gap-1">
                <div className={`w-3 h-3 rounded ${colors.bg}`} />
                <span className="text-gray-600">{diff.label}</span>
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

export default DifficultyDistributionInput;
