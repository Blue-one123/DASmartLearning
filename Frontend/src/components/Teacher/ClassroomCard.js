import {
  UserGroupIcon,
  EyeIcon,
  PencilIcon,
  ShareIcon,
  CheckCircleIcon,
  XCircleIcon,
} from '@heroicons/react/24/outline';

const ClassroomCard = ({ classroom, onView, onShare, onEdit, onToggleStatus }) => {
  return (
    <div className="card hover:shadow-lg transition-shadow">
      <div className="flex items-start justify-between mb-4">
        <div className="flex-1">
          <h3 className="text-xl font-bold text-gray-900">{classroom.name}</h3>
          <p className="text-sm text-gray-500">Khối {classroom.grade}</p>
        </div>
        <div className="flex items-center space-x-2">
          <div className="p-2 bg-primary-100 rounded-lg">
            <UserGroupIcon className="w-6 h-6 text-primary-600" />
          </div>
          {classroom.isActive !== false ? (
            <div className="flex items-center space-x-1 px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs font-medium">
              <CheckCircleIcon className="w-4 h-4" />
              <span>Hoạt động</span>
            </div>
          ) : (
            <div className="flex items-center space-x-1 px-2 py-1 bg-gray-100 text-gray-600 rounded-full text-xs font-medium">
              <XCircleIcon className="w-4 h-4" />
              <span>Vô hiệu</span>
            </div>
          )}
        </div>
      </div>

      <div className="space-y-2 mb-4">
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">Mã lớp:</span>
          <span className="font-mono font-semibold text-primary-600">
            {classroom.classCode}
          </span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">Năm học:</span>
          <span className="font-medium">{classroom.schoolYear}</span>
        </div>
        <div className="flex items-center justify-between text-sm">
          <span className="text-gray-600">Học sinh:</span>
          <span className="font-medium text-primary-600">
            {classroom.studentCount || classroom.students?.length || 0} học sinh
          </span>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <button
          onClick={() => onView(classroom)}
          className="flex items-center justify-center space-x-1 px-3 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors text-sm"
        >
          <EyeIcon className="w-4 h-4" />
          <span>Xem</span>
        </button>
        <button
          onClick={() => onShare(classroom)}
          className="flex items-center justify-center space-x-1 px-3 py-2 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition-colors text-sm"
        >
          <ShareIcon className="w-4 h-4" />
          <span>Chia sẻ</span>
        </button>
        <button
          onClick={() => onEdit(classroom)}
          className="flex items-center justify-center space-x-1 px-3 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors text-sm"
        >
          <PencilIcon className="w-4 h-4" />
          <span>Sửa</span>
        </button>
        <button
          onClick={() => onToggleStatus(classroom)}
          className={`flex items-center justify-center space-x-1 px-3 py-2 rounded-lg transition-colors text-sm ${
            classroom.isActive !== false
              ? 'bg-red-100 text-red-700 hover:bg-red-200'
              : 'bg-green-100 text-green-700 hover:bg-green-200'
          }`}
        >
          {classroom.isActive !== false ? (
            <>
              <XCircleIcon className="w-4 h-4" />
              <span>Tắt</span>
            </>
          ) : (
            <>
              <CheckCircleIcon className="w-4 h-4" />
              <span>Bật</span>
            </>
          )}
        </button>
      </div>
    </div>
  );
};

export default ClassroomCard;
