import {
  TrophyIcon,
  FireIcon,
  AcademicCapIcon,
} from '@heroicons/react/24/outline';

const LeaderboardItem = ({ student }) => {
  const getMedalColor = (rank) => {
    switch (rank) {
      case 1:
        return 'text-yellow-500';
      case 2:
        return 'text-gray-400';
      case 3:
        return 'text-orange-600';
      default:
        return 'text-gray-300';
    }
  };

  const getMedalBg = (rank) => {
    switch (rank) {
      case 1:
        return 'bg-yellow-50 border-yellow-200';
      case 2:
        return 'bg-gray-50 border-gray-200';
      case 3:
        return 'bg-orange-50 border-orange-200';
      default:
        return 'bg-white border-gray-200';
    }
  };

  return (
    <div className={`card ${getMedalBg(student.rank)} border-2`}>
      <div className="flex items-center space-x-4">
        <div className="flex items-center justify-center w-12 h-12">
          {student.rank <= 3 ? (
            <TrophyIcon className={`w-8 h-8 ${getMedalColor(student.rank)}`} />
          ) : (
            <span className="text-2xl font-bold text-gray-400">
              {student.rank}
            </span>
          )}
        </div>

        <div className="flex-1 min-w-0">
          <h3 className="text-lg font-semibold text-gray-900 truncate">
            {student.fullName}
          </h3>
          <div className="flex items-center space-x-4 text-sm text-gray-600 mt-1">
            <span className="flex items-center space-x-1">
              <FireIcon className="w-4 h-4" />
              <span>Level {student.level}</span>
            </span>
            <span className="flex items-center space-x-1">
              <AcademicCapIcon className="w-4 h-4" />
              <span>{student.testsCompleted || 0} bài</span>
            </span>
          </div>
        </div>

        <div className="text-right">
          <p className="text-2xl font-bold text-primary-600">
            {student.totalXP}
          </p>
          <p className="text-sm text-gray-500">XP</p>
        </div>
      </div>
    </div>
  );
};

export default LeaderboardItem;
