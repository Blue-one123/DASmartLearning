import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  PlusIcon, 
  MagnifyingGlassIcon,
  EyeIcon,
  TrashIcon,
  UserGroupIcon
} from '@heroicons/react/24/outline';
import adminService from '../../services/adminService';
import toast from 'react-hot-toast';

const ManageClassrooms = () => {
  const navigate = useNavigate();
  const [classrooms, setClassrooms] = useState([]);
  const [filteredClassrooms, setFilteredClassrooms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    fetchClassrooms();
  }, []);

  useEffect(() => {
    applyFilters();
  }, [classrooms, searchTerm]);

  const fetchClassrooms = async () => {
    try {
      setLoading(true);
      // Admin gets ALL classrooms from all teachers
      const response = await adminService.getAllClassrooms();
      setClassrooms(response.data || []);
    } catch (error) {
      console.error('Error fetching classrooms:', error);
      toast.error('Không thể tải danh sách lớp học');
    } finally {
      setLoading(false);
    }
  };

  const applyFilters = () => {
    let filtered = classrooms;

    if (searchTerm) {
      filtered = filtered.filter(c =>
        c.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        c.classCode?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        c.teacherName?.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    setFilteredClassrooms(filtered);
  };

  const handleDeleteClassroom = async (classroomId) => {
    if (!window.confirm('Bạn có chắc muốn xóa lớp học này?')) return;

    try {
      await adminService.deleteClassroom(classroomId);
      toast.success('Xóa lớp học thành công!');
      fetchClassrooms();
    } catch (error) {
      console.error('Error deleting classroom:', error);
      toast.error('Không thể xóa lớp học');
    }
  };

  const handleViewDetail = (classroomId) => {
    navigate(`/teacher/classes/${classroomId}`);
  };

  const getGradeBadge = (grade) => {
    const badges = {
      'GRADE_10': 'badge badge-info',
      'GRADE_11': 'badge badge-primary',
      'GRADE_12': 'badge badge-success',
    };
    const texts = {
      'GRADE_10': 'Lớp 10',
      'GRADE_11': 'Lớp 11',
      'GRADE_12': 'Lớp 12',
    };
    return { class: badges[grade] || 'badge', text: texts[grade] || grade };
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Quản lý lớp học</h1>
          <p className="text-gray-600 mt-1">Quản lý tất cả lớp học trong hệ thống</p>
        </div>
      </div>

      {/* Search */}
      <div className="card">
        <div className="relative">
          <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
          <input
            type="text"
            placeholder="Tìm kiếm lớp học, mã lớp, giáo viên..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="input-field pl-10"
          />
        </div>
      </div>

      {/* Statistics */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="card">
          <div className="text-sm text-gray-600">Tổng lớp học</div>
          <div className="text-2xl font-bold text-gray-900 mt-1">{classrooms.length}</div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Lớp 10</div>
          <div className="text-2xl font-bold text-primary-600 mt-1">
            {classrooms.filter(c => c.grade === 'GRADE_10').length}
          </div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Lớp 11</div>
          <div className="text-2xl font-bold text-secondary-600 mt-1">
            {classrooms.filter(c => c.grade === 'GRADE_11').length}
          </div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Lớp 12</div>
          <div className="text-2xl font-bold text-green-600 mt-1">
            {classrooms.filter(c => c.grade === 'GRADE_12').length}
          </div>
        </div>
      </div>

      {/* Classrooms Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredClassrooms.map((classroom) => {
          const gradeBadge = getGradeBadge(classroom.grade);
          
          return (
            <div key={classroom.id} className="card hover:shadow-lg transition-shadow">
              <div className="flex items-start justify-between mb-4">
                <div className="flex-1">
                  <h3 className="text-lg font-bold text-gray-900 mb-1">
                    {classroom.name}
                  </h3>
                  <p className="text-sm text-gray-600">Mã lớp: {classroom.classCode}</p>
                </div>
                <span className={gradeBadge.class}>{gradeBadge.text}</span>
              </div>

              <div className="space-y-2 mb-4">
                <div className="flex items-center text-sm text-gray-600">
                  <UserGroupIcon className="w-4 h-4 mr-2" />
                  <span>{classroom.studentCount || 0} học sinh</span>
                </div>
                <div className="text-sm text-gray-600">
                  <span className="font-medium">Giáo viên:</span> {classroom.teacherName || 'N/A'}
                </div>
                <div className="text-sm text-gray-600">
                  <span className="font-medium">Năm học:</span> {classroom.schoolYear}
                </div>
              </div>

              {classroom.description && (
                <p className="text-sm text-gray-600 mb-4 line-clamp-2">
                  {classroom.description}
                </p>
              )}

              <div className="flex space-x-2 pt-4 border-t border-gray-200">
                <button
                  onClick={() => handleViewDetail(classroom.id)}
                  className="flex-1 btn-secondary flex items-center justify-center space-x-2"
                >
                  <EyeIcon className="w-4 h-4" />
                  <span>Xem chi tiết</span>
                </button>
                <button
                  onClick={() => handleDeleteClassroom(classroom.id)}
                  className="btn-secondary text-red-600 hover:bg-red-50"
                >
                  <TrashIcon className="w-5 h-5" />
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {filteredClassrooms.length === 0 && (
        <div className="card text-center py-12">
          <UserGroupIcon className="w-16 h-16 text-gray-400 mx-auto mb-4" />
          <p className="text-gray-500">Không tìm thấy lớp học nào</p>
        </div>
      )}
    </div>
  );
};

export default ManageClassrooms;
