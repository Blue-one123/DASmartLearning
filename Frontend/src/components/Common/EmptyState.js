import { 
  ExclamationCircleIcon,
  FolderOpenIcon,
  DocumentTextIcon,
  UserGroupIcon,
  ChartBarIcon,
  QuestionMarkCircleIcon
} from '@heroicons/react/24/outline';

/**
 * EmptyState - Reusable empty state component
 * Provides consistent empty state UI across the application
 */
const EmptyState = ({ 
  icon: CustomIcon,
  iconType = 'default',
  title,
  description,
  action,
  actionText,
  secondaryAction,
  secondaryActionText,
  className = ''
}) => {
  // Default icons based on type
  const iconMap = {
    default: ExclamationCircleIcon,
    folder: FolderOpenIcon,
    document: DocumentTextIcon,
    users: UserGroupIcon,
    chart: ChartBarIcon,
    question: QuestionMarkCircleIcon
  };

  const Icon = CustomIcon || iconMap[iconType] || iconMap.default;

  return (
    <div className={`text-center py-12 px-4 ${className}`}>
      <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-gray-100 mb-4">
        <Icon className="w-8 h-8 text-gray-400" />
      </div>
      
      <h3 className="text-lg font-semibold text-gray-900 mb-2">
        {title}
      </h3>
      
      {description && (
        <p className="text-gray-600 mb-6 max-w-md mx-auto">
          {description}
        </p>
      )}
      
      {(action || secondaryAction) && (
        <div className="flex items-center justify-center gap-3">
          {action && actionText && (
            <button
              onClick={action}
              className="btn btn-primary"
            >
              {actionText}
            </button>
          )}
          
          {secondaryAction && secondaryActionText && (
            <button
              onClick={secondaryAction}
              className="btn btn-secondary"
            >
              {secondaryActionText}
            </button>
          )}
        </div>
      )}
    </div>
  );
};

export default EmptyState;
