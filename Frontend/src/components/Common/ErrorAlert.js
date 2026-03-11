import { 
  XMarkIcon,
  ExclamationTriangleIcon,
  ExclamationCircleIcon,
  InformationCircleIcon,
  CheckCircleIcon
} from '@heroicons/react/24/outline';

/**
 * ErrorAlert - Reusable alert component for errors, warnings, info, and success messages
 * Provides consistent alert UI across the application
 */
const ErrorAlert = ({ 
  type = 'error',
  title,
  message,
  onClose,
  onRetry,
  retryText = 'Thử lại',
  dismissible = true,
  className = ''
}) => {
  const typeConfig = {
    error: {
      bgColor: 'bg-red-50',
      borderColor: 'border-red-200',
      textColor: 'text-red-800',
      iconColor: 'text-red-500',
      Icon: ExclamationCircleIcon
    },
    warning: {
      bgColor: 'bg-yellow-50',
      borderColor: 'border-yellow-200',
      textColor: 'text-yellow-800',
      iconColor: 'text-yellow-500',
      Icon: ExclamationTriangleIcon
    },
    info: {
      bgColor: 'bg-blue-50',
      borderColor: 'border-blue-200',
      textColor: 'text-blue-800',
      iconColor: 'text-blue-500',
      Icon: InformationCircleIcon
    },
    success: {
      bgColor: 'bg-green-50',
      borderColor: 'border-green-200',
      textColor: 'text-green-800',
      iconColor: 'text-green-500',
      Icon: CheckCircleIcon
    }
  };

  const config = typeConfig[type] || typeConfig.error;
  const { bgColor, borderColor, textColor, iconColor, Icon } = config;

  return (
    <div 
      className={`
        ${bgColor} ${borderColor} ${textColor}
        border rounded-lg p-4
        ${className}
      `}
      role="alert"
    >
      <div className="flex items-start gap-3">
        <Icon className={`w-5 h-5 ${iconColor} flex-shrink-0 mt-0.5`} />
        
        <div className="flex-1 min-w-0">
          {title && (
            <h3 className="font-semibold mb-1">
              {title}
            </h3>
          )}
          
          {message && (
            <p className="text-sm">
              {message}
            </p>
          )}
          
          {onRetry && (
            <button
              onClick={onRetry}
              className={`
                mt-3 text-sm font-medium underline hover:no-underline
                ${textColor}
              `}
            >
              {retryText}
            </button>
          )}
        </div>
        
        {dismissible && onClose && (
          <button
            onClick={onClose}
            className={`
              p-1 rounded-lg hover:bg-black hover:bg-opacity-5
              ${iconColor}
              flex-shrink-0
            `}
            aria-label="Đóng"
          >
            <XMarkIcon className="w-5 h-5" />
          </button>
        )}
      </div>
    </div>
  );
};

export default ErrorAlert;
