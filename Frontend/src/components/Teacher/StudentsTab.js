import { useState, useEffect } from 'react';
import {
  MagnifyingGlassIcon,
  UserCircleIcon,
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import StudentProfileModal from './StudentProfileModal';
import StudentCard from './StudentCard';
import SkeletonLoader from '../Common/SkeletonLoader';
import ConfirmDialog from '../Common/ConfirmDialog';

const StudentsTab = ({ classroomId }) => {
  const [students, setStudents] = useState([]);
  const [filteredStudents, setFilteredStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedStudentId, setSelectedStudentId] = useState(null);
  const [showConfirmDialog, setShowConfirmDialog] = useState(false);
  const [studentToRemove, setStudentToRemove] = useState(null);

  useEffect(() => {
    if (classroomId) {
      fetchStudents();
    }
  }, [classroomId]);

  useEffect(() => {
    handleSearch();
  }, [searchQuery, students]);

  const fetchStudents = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getClassroomStudents(classroomId);
      setStudents(response.data || []);
      setFilteredStudents(response.data || []);
    } catch (error) {
      console.error('Error fetching students:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể tải danh sách học sinh';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy lớp học';
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền xem danh sách học sinh của lớp này';
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = () => {
    if (!searchQuery.trim()) {
      setFilteredStudents(students);
      return;
    }

    const query = searchQuery.toLowerCase();
    const filtered = students.filter(
      (student) =>
        student.fullName?.toLowerCase().includes(query) ||
        student.studentCode?.toLowerCase().includes(query)
    );
    setFilteredStudents(filtered);
  };

  const handleViewProfile = (student) => {
    setSelectedStudentId(student.id);
  };

  const handleRemoveStudent = (student) => {
    setStudentToRemove(student);
    setShowConfirmDialog(true);
  };

  const confirmRemoveStudent = async () => {
    if (!studentToRemove) return;

    try {
      await teacherService.removeStudent(classroomId, studentToRemove.id);
      toast.success('Đã xóa học sinh khỏi lớp');
      await fetchStudents();
    } catch (error) {
      console.error('Error removing student:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể xóa học sinh';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy học sinh hoặc lớp học';
        await fetchStudents(); // Refresh list
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền xóa học sinh khỏi lớp này';
      } else if (error.response?.status === 400) {
        errorMessage = error.response.data?.message || 'Học sinh không thuộc lớp học này';
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    }
  };

  if (loading) {
    return (
      <div className="space-y-6">
        {/* Search Bar Skeleton */}
        <div className="flex items-center space-x-4">
          <div className="flex-1 relative">
            <div className="skeleton h-10 w-full rounded-lg"></div>
          </div>
          <div className="skeleton h-5 w-20 rounded"></div>
        </div>
        {/* Students Grid Skeleton */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          <SkeletonLoader type="student-card" count={6} />
        </div>
      </div>
    );
  }

  return (
    <>
      <div className="space-y-6">
        {/* Search Bar */}
      <div className="flex items-center space-x-4">
        <div className="flex-1 relative">
          <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Tìm kiếm theo tên hoặc mã học sinh..."
            className="input-field pl-10"
          />
        </div>
        <span className="text-sm text-gray-500">
          {filteredStudents.length} học sinh
        </span>
      </div>

      {/* Students Grid */}
      {filteredStudents.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filteredStudents.map((student) => (
            <StudentCard
              key={student.id}
              student={student}
              onViewProfile={handleViewProfile}
              onRemove={handleRemoveStudent}
            />
          ))}
        </div>
      ) : (
        <div className="text-center py-12">
          <UserCircleIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <p className="text-gray-500">
            {searchQuery
              ? 'Không tìm thấy học sinh phù hợp'
              : 'Chưa có học sinh nào trong lớp'}
          </p>
        </div>
      )}
      </div>

      {/* Student Profile Modal */}
      {selectedStudentId && (
        <StudentProfileModal
          studentId={selectedStudentId}
          onClose={() => setSelectedStudentId(null)}
        />
      )}

      {/* Confirm Remove Dialog */}
      <ConfirmDialog
        isOpen={showConfirmDialog}
        onClose={() => {
          setShowConfirmDialog(false);
          setStudentToRemove(null);
        }}
        onConfirm={confirmRemoveStudent}
        title="Xóa học sinh khỏi lớp"
        message={`Bạn có chắc muốn xóa học sinh "${studentToRemove?.fullName}" khỏi lớp? Hành động này không thể hoàn tác.`}
        confirmText="Xóa"
        cancelText="Hủy"
        variant="danger"
      />
    </>
  );
};

export default StudentsTab;
