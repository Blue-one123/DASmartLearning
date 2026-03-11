import {
  UserCircleIcon,
  EyeIcon,
  TrashIcon,
} from '@heroicons/react/24/outline';

const StudentCard = ({ student, onViewProfile, onRemove }) => {
  return (
    <div className="card hover:shadow-lg transition-shadow">
      <div className="flex items-start space-x-4">
        <div className="p-3 bg-primary-100 rounded-full">
          <UserCircleIcon className="w-8 h-8 text-primary-600" />
        </div>
        <div className="flex-1 min-w-0">
          <h3 className="text-lg font-semibold text-gray-900 truncate">
            {student.fullName}
          </h3>
          <p className="text-sm text-gray-500 font-mono">
            {student.studentCode}
          </p>
        </div>
      </div>

      <div className="mt-4 space-y-2">
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">XP:</span>
          <span className="font-semibold text-primary-600">
            {student.totalXP || 0}
          </span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">Level:</span>
          <span className="font-semibold">{student.level || 1}</span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">Điểm TB:</span>
          <span className="font-semibold">
            {student.avgScore ? student.avgScore.toFixed(1) : 'N/A'}
          </span>
        </div>
      </div>

      <div className="mt-4 grid grid-cols-2 gap-2">
        <button
          onClick={() => onViewProfile(student)}
          className="flex items-center justify-center space-x-1 px-3 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors text-sm"
        >
          <EyeIcon className="w-4 h-4" />
          <span>Xem</span>
        </button>
        <button
          onClick={() => onRemove(student)}
          className="flex items-center justify-center space-x-1 px-3 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition-colors text-sm"
        >
          <TrashIcon className="w-4 h-4" />
          <span>Xóa</span>
        </button>
      </div>
    </div>
  );
};

export default StudentCard;
