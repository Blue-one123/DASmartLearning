import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { 
  PlusIcon, 
  UserGroupIcon,
  FunnelIcon
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import ShareCodeModal from '../../components/Teacher/ShareCodeModal';
import ClassroomCard from '../../components/Teacher/ClassroomCard';
import SkeletonLoader from '../../components/Common/SkeletonLoader';
import ConfirmDialog from '../../components/Common/ConfirmDialog';

const MyClasses = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [classes, setClasses] = useState([]);
  const [filteredClasses, setFilteredClasses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showShareModal, setShowShareModal] = useState(false);
  const [showConfirmDialog, setShowConfirmDialog] = useState(false);
  const [confirmAction, setConfirmAction] = useState(null);
  const [selectedClass, setSelectedClass] = useState(null);
  const [statusFilter, setStatusFilter] = useState('all');
  const [newClass, setNewClass] = useState({
    name: '',
    grade: '4',
    schoolYear: '2024-2025',
  });
  const [editClass, setEditClass] = useState({
    name: '',
    grade: '',
    schoolYear: '',
  });
  const [formErrors, setFormErrors] = useState({});

  useEffect(() => {
    if (user?.id) {
      fetchClasses();
    }
  }, [user]);

  useEffect(() => {
    filterClasses();
  }, [classes, statusFilter]);

  const fetchClasses = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getMyClassrooms(user.id);
      setClasses(response.data || []);
    } catch (error) {
      console.error('Error fetching classes:', error);
      const errorMessage = error.userMessage || 'Không thể tải danh sách lớp học';
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const filterClasses = () => {
    if (statusFilter === 'all') {
      setFilteredClasses(classes);
    } else if (statusFilter === 'active') {
      setFilteredClasses(classes.filter(c => c.isActive !== false));
    } else if (statusFilter === 'inactive') {
      setFilteredClasses(classes.filter(c => c.isActive === false));
    }
  };

  const validateForm = (formData) => {
    const errors = {};
    
    if (!formData.name || formData.name.trim() === '') {
      errors.name = 'Tên lớp không được để trống';
    } else if (formData.name.length > 50) {
      errors.name = 'Tên lớp không được vượt quá 50 ký tự';
    }
    
    if (!formData.grade || !['1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11', '12'].includes(formData.grade)) {
      errors.grade = 'Khối phải từ 1-12';
    }
    
    const yearPattern = /^\d{4}-\d{4}$/;
    if (!formData.schoolYear || !yearPattern.test(formData.schoolYear)) {
      errors.schoolYear = 'Năm học phải có định dạng YYYY-YYYY';
    }
    
    return errors;
  };

  const handleCreateClass = async (e) => {
    e.preventDefault();
    
    // Validate form
    const errors = validateForm(newClass);
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }
    
    try {
      setSubmitting(true);
      const response = await teacherService.createClassroom({
        ...newClass,
        teacher: { id: user.id }
      });
      
      // Show success message with class code
      const classCode = response.data?.classCode || 'N/A';
      toast.success(
        <div>
          <p className="font-semibold">Tạo lớp học thành công!</p>
          <p className="text-sm mt-1">Mã lớp: <span className="font-mono font-bold">{classCode}</span></p>
        </div>,
        { duration: 5000 }
      );
      
      setShowCreateModal(false);
      setNewClass({ name: '', grade: '4', schoolYear: '2024-2025' });
      setFormErrors({});
      
      // Auto-refresh list
      await fetchClasses();
    } catch (error) {
      console.error('Error creating class:', error);
      
      // Handle specific error cases with user-friendly messages
      let errorMessage = 'Không thể tạo lớp học';
      
      if (error.response?.status === 409) {
        errorMessage = 'Mã lớp đã tồn tại. Vui lòng thử lại!';
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền tạo lớp học';
      } else if (error.response?.status === 400) {
        // Show validation errors from backend
        if (error.response.data?.errors) {
          const backendErrors = error.response.data.errors;
          setFormErrors(backendErrors);
          errorMessage = 'Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.';
        } else {
          errorMessage = error.response.data?.message || 'Dữ liệu không hợp lệ';
        }
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setSubmitting(false);
    }
  };

  const handleEditClass = async (e) => {
    e.preventDefault();
    
    // Validate form
    const errors = validateForm(editClass);
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }
    
    try {
      setSubmitting(true);
      await teacherService.updateClassroom(selectedClass.id, editClass);
      toast.success('Cập nhật lớp học thành công!');
      setShowEditModal(false);
      setSelectedClass(null);
      setEditClass({ name: '', grade: '', schoolYear: '' });
      setFormErrors({});
      await fetchClasses();
    } catch (error) {
      console.error('Error updating class:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể cập nhật lớp học';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy lớp học';
        setShowEditModal(false);
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền chỉnh sửa lớp học này';
      } else if (error.response?.status === 400) {
        // Show validation errors from backend
        if (error.response.data?.errors) {
          const backendErrors = error.response.data.errors;
          setFormErrors(backendErrors);
          errorMessage = 'Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.';
        } else {
          errorMessage = error.response.data?.message || 'Dữ liệu không hợp lệ';
        }
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleStatus = (classroom) => {
    const newStatus = !classroom.isActive;
    const action = newStatus ? 'kích hoạt' : 'vô hiệu hóa';
    
    setSelectedClass(classroom);
    setConfirmAction({
      title: `${action.charAt(0).toUpperCase() + action.slice(1)} lớp học`,
      message: `Bạn có chắc muốn ${action} lớp "${classroom.name}"?`,
      onConfirm: async () => {
        try {
          await teacherService.toggleClassroomStatus(classroom.id, newStatus);
          toast.success(`Đã ${action} lớp học thành công!`);
          await fetchClasses();
        } catch (error) {
          console.error('Error toggling status:', error);
          
          // Handle specific error cases
          let errorMessage = `Không thể ${action} lớp học`;
          
          if (error.response?.status === 404) {
            errorMessage = 'Không tìm thấy lớp học';
          } else if (error.response?.status === 403) {
            errorMessage = 'Bạn không có quyền thay đổi trạng thái lớp học này';
          } else if (error.userMessage) {
            errorMessage = error.userMessage;
          }
          
          toast.error(errorMessage);
        }
      },
      variant: newStatus ? 'info' : 'warning'
    });
    setShowConfirmDialog(true);
  };

  const handleViewDetail = (classroom) => {
    navigate(`/teacher/classes/${classroom.id}`);
  };

  const handleShareCode = (classroom) => {
    setSelectedClass(classroom);
    setShowShareModal(true);
  };

  const handleEditClick = (classroom) => {
    setSelectedClass(classroom);
    setEditClass({
      name: classroom.name,
      grade: classroom.grade,
      schoolYear: classroom.schoolYear,
    });
    setFormErrors({});
    setShowEditModal(true);
  };

  const handleCopyCode = (classCode) => {
    navigator.clipboard.writeText(classCode);
    toast.success('Đã sao chép mã lớp!');
  };

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div className="space-y-2">
            <div className="skeleton h-9 w-64"></div>
            <div className="skeleton h-5 w-96"></div>
          </div>
          <div className="skeleton h-10 w-32 rounded-lg"></div>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-6">
          <SkeletonLoader type="classroom-card" count={6} />
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Lớp học của tôi</h1>
          <p className="text-gray-600 mt-1">Quản lý các lớp học bạn đang phụ trách</p>
        </div>
        <button
          onClick={() => {
            setShowCreateModal(true);
            setFormErrors({});
          }}
          className="btn-primary flex items-center justify-center space-x-2"
        >
          <PlusIcon className="w-5 h-5" />
          <span>Tạo lớp mới</span>
        </button>
      </div>

      {/* Filter */}
      <div className="flex items-center space-x-3">
        <FunnelIcon className="w-5 h-5 text-gray-500" />
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="input-field w-auto"
        >
          <option value="all">Tất cả lớp học</option>
          <option value="active">Đang hoạt động</option>
          <option value="inactive">Đã vô hiệu hóa</option>
        </select>
        <span className="text-sm text-gray-500">
          ({filteredClasses.length} lớp)
        </span>
      </div>

      {/* Classes Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-6">
        {filteredClasses.map((classroom) => (
          <ClassroomCard
            key={classroom.id}
            classroom={classroom}
            onView={handleViewDetail}
            onShare={handleShareCode}
            onEdit={handleEditClick}
            onToggleStatus={handleToggleStatus}
          />
        ))}

        {filteredClasses.length === 0 && classes.length > 0 && (
          <div className="col-span-full text-center py-12">
            <FunnelIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
            <p className="text-gray-500">Không có lớp học nào phù hợp với bộ lọc</p>
          </div>
        )}

        {classes.length === 0 && (
          <div className="col-span-full text-center py-12">
            <UserGroupIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
            <p className="text-gray-500">Bạn chưa có lớp học nào</p>
            <button
              onClick={() => {
                setShowCreateModal(true);
                setFormErrors({});
              }}
              className="mt-4 btn-primary"
            >
              Tạo lớp đầu tiên
            </button>
          </div>
        )}
      </div>

      {/* Create Class Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl p-6 max-w-md w-full">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">Tạo lớp học mới</h2>
            
            <form onSubmit={handleCreateClass} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Tên lớp <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={newClass.name}
                  onChange={(e) => {
                    setNewClass({ ...newClass, name: e.target.value });
                    if (formErrors.name) {
                      setFormErrors({ ...formErrors, name: null });
                    }
                  }}
                  placeholder="VD: 4A, 5B"
                  className={`input-field ${formErrors.name ? 'border-red-500' : ''}`}
                />
                {formErrors.name && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.name}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Khối <span className="text-red-500">*</span>
                </label>
                <select
                  value={newClass.grade}
                  onChange={(e) => {
                    setNewClass({ ...newClass, grade: e.target.value });
                    if (formErrors.grade) {
                      setFormErrors({ ...formErrors, grade: null });
                    }
                  }}
                  className={`input-field ${formErrors.grade ? 'border-red-500' : ''}`}
                >
                  <optgroup label="Tiểu học">
                    <option value="1">Khối 1</option>
                    <option value="2">Khối 2</option>
                    <option value="3">Khối 3</option>
                    <option value="4">Khối 4</option>
                    <option value="5">Khối 5</option>
                  </optgroup>
                  <optgroup label="THCS">
                    <option value="6">Khối 6</option>
                    <option value="7">Khối 7</option>
                    <option value="8">Khối 8</option>
                    <option value="9">Khối 9</option>
                  </optgroup>
                  <optgroup label="THPT">
                    <option value="10">Khối 10</option>
                    <option value="11">Khối 11</option>
                    <option value="12">Khối 12</option>
                  </optgroup>
                </select>
                {formErrors.grade && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.grade}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Năm học <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={newClass.schoolYear}
                  onChange={(e) => {
                    setNewClass({ ...newClass, schoolYear: e.target.value });
                    if (formErrors.schoolYear) {
                      setFormErrors({ ...formErrors, schoolYear: null });
                    }
                  }}
                  placeholder="2024-2025"
                  className={`input-field ${formErrors.schoolYear ? 'border-red-500' : ''}`}
                />
                {formErrors.schoolYear && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.schoolYear}</p>
                )}
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowCreateModal(false);
                    setFormErrors({});
                  }}
                  disabled={submitting}
                  className="flex-1 btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  Hủy
                </button>
                <button 
                  type="submit" 
                  disabled={submitting}
                  className="flex-1 btn-primary disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
                >
                  {submitting ? (
                    <>
                      <div className="loading-spinner mr-2" style={{ width: '16px', height: '16px', borderWidth: '2px' }}></div>
                      Đang tạo...
                    </>
                  ) : (
                    'Tạo lớp'
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Class Modal */}
      {showEditModal && selectedClass && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl p-6 max-w-md w-full">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">Chỉnh sửa lớp học</h2>
            
            <form onSubmit={handleEditClass} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Tên lớp <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={editClass.name}
                  onChange={(e) => {
                    setEditClass({ ...editClass, name: e.target.value });
                    if (formErrors.name) {
                      setFormErrors({ ...formErrors, name: null });
                    }
                  }}
                  placeholder="VD: 4A, 5B"
                  className={`input-field ${formErrors.name ? 'border-red-500' : ''}`}
                />
                {formErrors.name && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.name}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Khối <span className="text-red-500">*</span>
                </label>
                <select
                  value={editClass.grade}
                  onChange={(e) => {
                    setEditClass({ ...editClass, grade: e.target.value });
                    if (formErrors.grade) {
                      setFormErrors({ ...formErrors, grade: null });
                    }
                  }}
                  className={`input-field ${formErrors.grade ? 'border-red-500' : ''}`}
                >
                  <optgroup label="Tiểu học">
                    <option value="1">Khối 1</option>
                    <option value="2">Khối 2</option>
                    <option value="3">Khối 3</option>
                    <option value="4">Khối 4</option>
                    <option value="5">Khối 5</option>
                  </optgroup>
                  <optgroup label="THCS">
                    <option value="6">Khối 6</option>
                    <option value="7">Khối 7</option>
                    <option value="8">Khối 8</option>
                    <option value="9">Khối 9</option>
                  </optgroup>
                  <optgroup label="THPT">
                    <option value="10">Khối 10</option>
                    <option value="11">Khối 11</option>
                    <option value="12">Khối 12</option>
                  </optgroup>
                </select>
                {formErrors.grade && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.grade}</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Năm học <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={editClass.schoolYear}
                  onChange={(e) => {
                    setEditClass({ ...editClass, schoolYear: e.target.value });
                    if (formErrors.schoolYear) {
                      setFormErrors({ ...formErrors, schoolYear: null });
                    }
                  }}
                  placeholder="2024-2025"
                  className={`input-field ${formErrors.schoolYear ? 'border-red-500' : ''}`}
                />
                {formErrors.schoolYear && (
                  <p className="text-red-500 text-sm mt-1">{formErrors.schoolYear}</p>
                )}
              </div>

              <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-3">
                <p className="text-sm text-yellow-800">
                  <strong>Lưu ý:</strong> Mã lớp không thể thay đổi sau khi tạo
                </p>
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowEditModal(false);
                    setSelectedClass(null);
                    setFormErrors({});
                  }}
                  disabled={submitting}
                  className="flex-1 btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  Hủy
                </button>
                <button 
                  type="submit" 
                  disabled={submitting}
                  className="flex-1 btn-primary disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
                >
                  {submitting ? (
                    <>
                      <div className="loading-spinner mr-2" style={{ width: '16px', height: '16px', borderWidth: '2px' }}></div>
                      Đang cập nhật...
                    </>
                  ) : (
                    'Cập nhật'
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Share Code Modal */}
      {showShareModal && selectedClass && (
        <ShareCodeModal
          classroom={selectedClass}
          onClose={() => {
            setShowShareModal(false);
            setSelectedClass(null);
          }}
        />
      )}

      {/* Confirm Dialog */}
      {showConfirmDialog && confirmAction && (
        <ConfirmDialog
          isOpen={showConfirmDialog}
          onClose={() => {
            setShowConfirmDialog(false);
            setConfirmAction(null);
            setSelectedClass(null);
          }}
          onConfirm={confirmAction.onConfirm}
          title={confirmAction.title}
          message={confirmAction.message}
          variant={confirmAction.variant}
          confirmText="Xác nhận"
          cancelText="Hủy"
        />
      )}
    </div>
  );
};

export default MyClasses;
