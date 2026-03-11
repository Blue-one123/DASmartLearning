import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  UserPlusIcon,
  ArrowLeftIcon,
  CheckCircleIcon,
  XCircleIcon,
  ClockIcon,
  UserGroupIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import teacherService from '../../services/teacherService';
import Breadcrumb from '../../components/Common/Breadcrumb';

const EnrollmentRequests = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedRequests, setSelectedRequests] = useState([]);
  const [processingId, setProcessingId] = useState(null);
  const [rejectModalOpen, setRejectModalOpen] = useState(false);
  const [rejectingRequest, setRejectingRequest] = useState(null);
  const [rejectReason, setRejectReason] = useState('');

  useEffect(() => {
    if (user?.id) {
      fetchRequests();
    }
  }, [user]);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getAllEnrollmentRequests();
      setRequests(response.data || []);
    } catch (error) {
      toast.error('Không thể tải danh sách yêu cầu');
    } finally {
      setLoading(false);
    }
  };

  const handleApprove = async (requestId) => {
    try {
      setProcessingId(requestId);
      await teacherService.approveEnrollmentRequest(requestId);
      toast.success('Đã duyệt học sinh vào lớp');
      setRequests(requests.filter(r => r.id !== requestId));
    } catch (error) {
      toast.error(error.userMessage || 'Không thể duyệt yêu cầu');
    } finally {
      setProcessingId(null);
    }
  };

  const handleApproveSelected = async () => {
    if (selectedRequests.length === 0) {
      toast.warning('Vui lòng chọn ít nhất một yêu cầu');
      return;
    }
    try {
      setProcessingId('multiple');
      const response = await teacherService.approveMultipleEnrollmentRequests(selectedRequests);
      toast.success(response.message || `Đã duyệt ${selectedRequests.length} yêu cầu`);
      setRequests(requests.filter(r => !selectedRequests.includes(r.id)));
      setSelectedRequests([]);
    } catch (error) {
      toast.error(error.userMessage || 'Không thể duyệt các yêu cầu');
    } finally {
      setProcessingId(null);
    }
  };

  const openRejectModal = (request) => {
    setRejectingRequest(request);
    setRejectReason('');
    setRejectModalOpen(true);
  };

  const handleReject = async () => {
    if (!rejectingRequest) return;
    try {
      setProcessingId(rejectingRequest.id);
      await teacherService.rejectEnrollmentRequest(rejectingRequest.id, rejectReason);
      toast.success('Đã từ chối yêu cầu');
      setRequests(requests.filter(r => r.id !== rejectingRequest.id));
      setRejectModalOpen(false);
      setRejectingRequest(null);
    } catch (error) {
      toast.error(error.userMessage || 'Không thể từ chối yêu cầu');
    } finally {
      setProcessingId(null);
    }
  };

  const toggleSelectAll = () => {
    if (selectedRequests.length === requests.length) {
      setSelectedRequests([]);
    } else {
      setSelectedRequests(requests.map(r => r.id));
    }
  };

  const toggleSelect = (requestId) => {
    if (selectedRequests.includes(requestId)) {
      setSelectedRequests(selectedRequests.filter(id => id !== requestId));
    } else {
      setSelectedRequests([...selectedRequests, requestId]);
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return '';
    return new Date(dateString).toLocaleString('vi-VN');
  };

  // Group requests by classroom
  const groupedRequests = requests.reduce((acc, request) => {
    const classroomId = request.classroomId;
    if (!acc[classroomId]) {
      acc[classroomId] = {
        classroomName: request.classroomName,
        requests: []
      };
    }
    acc[classroomId].requests.push(request);
    return acc;
  }, {});

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Breadcrumb */}
      <Breadcrumb 
        items={[
          { label: 'Dashboard', href: '/teacher' },
          { label: 'Duyệt học sinh' }
        ]}
      />

      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate('/teacher')}
            className="flex items-center gap-2 text-gray-600 hover:text-gray-900"
          >
            <ArrowLeftIcon className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
              <UserPlusIcon className="w-7 h-7 text-primary-600" />
              Duyệt học sinh vào lớp
            </h1>
            <p className="text-gray-500 mt-1">
              {requests.length > 0 
                ? `Có ${requests.length} yêu cầu đang chờ duyệt`
                : 'Không có yêu cầu nào đang chờ'}
            </p>
          </div>
        </div>

        {selectedRequests.length > 0 && (
          <button
            onClick={handleApproveSelected}
            disabled={processingId === 'multiple'}
            className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50"
          >
            {processingId === 'multiple' ? (
              <span className="animate-spin">⏳</span>
            ) : (
              <CheckCircleIcon className="w-5 h-5" />
            )}
            Duyệt {selectedRequests.length} yêu cầu
          </button>
        )}
      </div>

      {requests.length === 0 ? (
        <div className="card text-center py-12">
          <CheckCircleIcon className="w-16 h-16 mx-auto text-green-300 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 mb-2">
            Không có yêu cầu nào
          </h3>
          <p className="text-gray-500">
            Tất cả yêu cầu tham gia lớp đã được xử lý
          </p>
        </div>
      ) : (
        <>
          {/* Select all */}
          <div className="flex items-center gap-2 px-4">
            <input
              type="checkbox"
              checked={selectedRequests.length === requests.length && requests.length > 0}
              onChange={toggleSelectAll}
              className="w-4 h-4 text-blue-600 rounded"
            />
            <span className="text-sm text-gray-600">
              {selectedRequests.length > 0 ? `Đã chọn ${selectedRequests.length}` : 'Chọn tất cả'}
            </span>
          </div>

          {/* Grouped by classroom */}
          {Object.entries(groupedRequests).map(([classroomId, group]) => (
            <div key={classroomId} className="card">
              <div className="flex items-center gap-2 mb-4 pb-3 border-b">
                <UserGroupIcon className="w-5 h-5 text-primary-600" />
                <h3 className="font-semibold text-gray-900">
                  Lớp {group.classroomName}
                </h3>
                <span className="px-2 py-0.5 bg-yellow-100 text-yellow-700 text-xs font-medium rounded-full">
                  {group.requests.length} yêu cầu
                </span>
              </div>

              <div className="space-y-3">
                {group.requests.map((request) => (
                  <div
                    key={request.id}
                    className="bg-gray-50 border rounded-lg p-4 flex items-center justify-between hover:shadow-md transition-shadow"
                  >
                    <div className="flex items-center gap-4">
                      <input
                        type="checkbox"
                        checked={selectedRequests.includes(request.id)}
                        onChange={() => toggleSelect(request.id)}
                        className="w-4 h-4 text-blue-600 rounded"
                      />
                      
                      {/* Avatar */}
                      <div className="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center">
                        {request.studentAvatar ? (
                          <img src={request.studentAvatar} alt="" className="w-12 h-12 rounded-full object-cover" />
                        ) : (
                          <span className="text-blue-600 font-semibold text-lg">
                            {request.studentName?.charAt(0) || '?'}
                          </span>
                        )}
                      </div>

                      {/* Info */}
                      <div>
                        <h4 className="font-medium text-gray-900">{request.studentName}</h4>
                        <p className="text-sm text-gray-500">
                          {request.studentCode && <span>Mã HS: {request.studentCode} • </span>}
                          <ClockIcon className="w-3 h-3 inline" /> {formatDate(request.createdAt)}
                        </p>
                        {request.message && (
                          <p className="text-sm text-gray-600 mt-1 italic">"{request.message}"</p>
                        )}
                      </div>
                    </div>

                    {/* Actions */}
                    <div className="flex gap-2">
                      <button
                        onClick={() => handleApprove(request.id)}
                        disabled={processingId === request.id}
                        className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 flex items-center gap-1"
                      >
                        {processingId === request.id ? '...' : <CheckCircleIcon className="w-4 h-4" />} Duyệt
                      </button>
                      <button
                        onClick={() => openRejectModal(request)}
                        disabled={processingId === request.id}
                        className="px-4 py-2 bg-red-100 text-red-600 rounded-lg hover:bg-red-200 disabled:opacity-50 flex items-center gap-1"
                      >
                        <XCircleIcon className="w-4 h-4" /> Từ chối
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </>
      )}

      {/* Reject Modal */}
      {rejectModalOpen && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md">
            <h3 className="text-lg font-semibold mb-4">Từ chối yêu cầu</h3>
            <p className="text-gray-600 mb-4">
              Bạn có chắc muốn từ chối yêu cầu của <strong>{rejectingRequest?.studentName}</strong>?
            </p>
            <textarea
              value={rejectReason}
              onChange={(e) => setRejectReason(e.target.value)}
              placeholder="Lý do từ chối (không bắt buộc)"
              className="w-full border rounded-lg p-3 mb-4 resize-none"
              rows={3}
            />
            <div className="flex justify-end gap-3">
              <button
                onClick={() => setRejectModalOpen(false)}
                className="px-4 py-2 border rounded-lg hover:bg-gray-50"
              >
                Hủy
              </button>
              <button
                onClick={handleReject}
                disabled={processingId === rejectingRequest?.id}
                className="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 disabled:opacity-50"
              >
                {processingId === rejectingRequest?.id ? 'Đang xử lý...' : 'Từ chối'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default EnrollmentRequests;
