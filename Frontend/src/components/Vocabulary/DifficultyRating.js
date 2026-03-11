import React, { useState } from 'react';
import {
  CheckCircleIcon,
  FaceSmileIcon,
  HandThumbUpIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';

const DifficultyRating = ({ onRate }) => {
  const [selectedRating, setSelectedRating] = useState(null);

  const ratings = [
    {
      value: 1,
      label: 'Đã biết',
      description: 'Tôi đã biết từ này rồi',
      icon: CheckCircleIcon,
      color: 'green',
      bgColor: 'bg-green-50',
      hoverColor: 'hover:bg-green-100',
      borderColor: 'border-green-500',
      textColor: 'text-green-700',
      iconColor: 'text-green-600',
    },
    {
      value: 2,
      label: 'Dễ',
      description: 'Từ này khá dễ nhớ',
      icon: FaceSmileIcon,
      color: 'blue',
      bgColor: 'bg-blue-50',
      hoverColor: 'hover:bg-blue-100',
      borderColor: 'border-blue-500',
      textColor: 'text-blue-700',
      iconColor: 'text-blue-600',
    },
    {
      value: 3,
      label: 'Bình thường',
      description: 'Cần ôn tập thêm',
      icon: HandThumbUpIcon,
      color: 'yellow',
      bgColor: 'bg-yellow-50',
      hoverColor: 'hover:bg-yellow-100',
      borderColor: 'border-yellow-500',
      textColor: 'text-yellow-700',
      iconColor: 'text-yellow-600',
    },
    {
      value: 4,
      label: 'Khó',
      description: 'Từ này khó nhớ',
      icon: ExclamationTriangleIcon,
      color: 'red',
      bgColor: 'bg-red-50',
      hoverColor: 'hover:bg-red-100',
      borderColor: 'border-red-500',
      textColor: 'text-red-700',
      iconColor: 'text-red-600',
    },
  ];

  const handleRating = (value) => {
    setSelectedRating(value);
    // Small delay for visual feedback
    setTimeout(() => {
      onRate(value);
      setSelectedRating(null);
    }, 300);
  };

  return (
    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
      {ratings.map((rating) => {
        const Icon = rating.icon;
        const isSelected = selectedRating === rating.value;

        return (
          <button
            key={rating.value}
            onClick={() => handleRating(rating.value)}
            disabled={selectedRating !== null}
            className={`p-4 rounded-xl border-2 transition-all duration-200 ${
              isSelected
                ? `${rating.bgColor} ${rating.borderColor} scale-105 shadow-lg`
                : `${rating.bgColor} border-transparent ${rating.hoverColor} hover:scale-105 hover:shadow-md`
            } ${selectedRating !== null && !isSelected ? 'opacity-50' : ''}`}
          >
            <div className="flex flex-col items-center space-y-2">
              <Icon className={`w-8 h-8 ${rating.iconColor}`} />
              <div className="text-center">
                <div className={`font-bold ${rating.textColor} text-lg`}>
                  {rating.label}
                </div>
                <div className="text-xs text-gray-600 mt-1">
                  {rating.description}
                </div>
              </div>
            </div>
          </button>
        );
      })}
    </div>
  );
};

export default DifficultyRating;
