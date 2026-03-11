const SkeletonLoader = ({ type = 'card', count = 1 }) => {
  const renderSkeleton = () => {
    switch (type) {
      case 'card':
        return (
          <div className="card space-y-4 animate-pulse">
            <div className="skeleton-title"></div>
            <div className="skeleton-text"></div>
            <div className="skeleton-text w-2/3"></div>
          </div>
        );
      
      case 'question-card':
        return (
          <div className="card space-y-4 animate-pulse">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <div className="skeleton h-5 w-12 rounded"></div>
                <div className="skeleton h-5 w-20 rounded-full"></div>
                <div className="skeleton h-5 w-16 rounded-full"></div>
              </div>
              <div className="skeleton h-5 w-16 rounded"></div>
            </div>
            <div className="space-y-2">
              <div className="skeleton-text"></div>
              <div className="skeleton-text w-3/4"></div>
            </div>
            <div className="flex items-center gap-3">
              <div className="skeleton h-4 w-24 rounded"></div>
              <div className="skeleton h-4 w-20 rounded"></div>
              <div className="skeleton h-4 w-16 rounded"></div>
            </div>
            <div className="flex items-center justify-end gap-2 pt-3 border-t border-gray-100">
              <div className="skeleton h-8 w-16 rounded-lg"></div>
              <div className="skeleton h-8 w-16 rounded-lg"></div>
              <div className="skeleton h-8 w-20 rounded-lg"></div>
              <div className="skeleton h-8 w-14 rounded-lg"></div>
            </div>
          </div>
        );
      
      case 'classroom-card':
        return (
          <div className="card space-y-4 animate-pulse">
            <div className="flex items-center justify-between">
              <div className="skeleton h-8 w-8 rounded-lg"></div>
              <div className="skeleton h-6 w-20 rounded-full"></div>
            </div>
            <div className="skeleton-title"></div>
            <div className="space-y-2">
              <div className="skeleton-text w-3/4"></div>
              <div className="skeleton-text w-1/2"></div>
            </div>
            <div className="flex space-x-2 pt-2">
              <div className="skeleton h-9 w-full rounded-lg"></div>
              <div className="skeleton h-9 w-full rounded-lg"></div>
            </div>
          </div>
        );
      
      case 'student-card':
        return (
          <div className="card animate-pulse">
            <div className="flex items-start space-x-4">
              <div className="skeleton-avatar"></div>
              <div className="flex-1 space-y-2">
                <div className="skeleton-title"></div>
                <div className="skeleton-text w-1/2"></div>
                <div className="skeleton-text w-3/4"></div>
              </div>
            </div>
            <div className="flex space-x-2 mt-4">
              <div className="skeleton h-9 flex-1 rounded-lg"></div>
              <div className="skeleton h-9 flex-1 rounded-lg"></div>
            </div>
          </div>
        );
      
      case 'leaderboard-item':
        return (
          <div className="card animate-pulse">
            <div className="flex items-center space-x-4">
              <div className="skeleton h-10 w-10 rounded-full"></div>
              <div className="skeleton-avatar"></div>
              <div className="flex-1 space-y-2">
                <div className="skeleton-text w-1/3"></div>
                <div className="skeleton-text w-1/4"></div>
              </div>
              <div className="skeleton h-8 w-16 rounded"></div>
            </div>
          </div>
        );
      
      case 'stats-card':
        return (
          <div className="card animate-pulse">
            <div className="flex items-center space-x-4">
              <div className="skeleton h-12 w-12 rounded-xl"></div>
              <div className="flex-1 space-y-2">
                <div className="skeleton-text w-1/2"></div>
                <div className="skeleton h-8 w-20 rounded"></div>
              </div>
            </div>
          </div>
        );
      
      case 'table-row':
        return (
          <div className="animate-pulse">
            <div className="flex items-center space-x-4 py-3 border-b border-gray-200">
              <div className="skeleton-text w-1/4"></div>
              <div className="skeleton-text w-1/4"></div>
              <div className="skeleton-text w-1/6"></div>
              <div className="skeleton h-6 w-16 rounded-full"></div>
            </div>
          </div>
        );
      
      case 'chart':
        return (
          <div className="card animate-pulse">
            <div className="skeleton-title mb-4"></div>
            <div className="h-64 skeleton rounded-lg"></div>
          </div>
        );
      
      case 'text':
        return <div className="skeleton-text animate-pulse"></div>;
      
      case 'title':
        return <div className="skeleton-title animate-pulse"></div>;
      
      default:
        return <div className="skeleton h-20 w-full animate-pulse"></div>;
    }
  };

  return (
    <>
      {Array.from({ length: count }).map((_, index) => (
        <div key={index}>{renderSkeleton()}</div>
      ))}
    </>
  );
};

export default SkeletonLoader;
