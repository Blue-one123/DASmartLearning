import { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import teacherService from '../../services/teacherService';

const EnrollmentRequestsTab = ({ classroomId, onRequestProcessed }) => {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedRequests, setSelectedRequests] = useState([]);
  const [processingId, setProcessingId] = useState(null);
  const [rejectModalOpen, setRejectModalOpen] = useState(false);
  const [rejectingRequest, setRejectingRequest] = useState(null);
  const [rejectReason, setRejectReason] = useState('');

  useEffect(() => {
    fetchRequests();
  }, [classroomId]);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      const response = classroomId 
        ? await teacherService.getClassroomEnrollmentRequests(classroomId)
        : await teacherService.getAllEnrollmentRequests();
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
      onRequestProcessed?.();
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
      onRequestProcessed?.();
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
      onRequestProcessed?.();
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

  if (loading) {
    return (
      <div className="flex justify-center items-center py-8">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (requests.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
        <p className="mt-2">Không có yêu cầu nào đang chờ duyệt</p>
      </div>
    );
  }

  return (
    <div>
      {/* Header with bulk actions */}
      <div className="flex justify-between items-center mb-4">
        <div className="flex items-center gap-2">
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
        {selectedRequests.length > 0 && (
          <button
            onClick={handleApproveSelected}
            disabled={processingId === 'multiple'}
            className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 flex items-center gap-2"
          >
            {processingId === 'multiple' ? (
              <span className="animate-spin">⏳</span>
            ) : (
              <span>✓</span>
            )}
            Duyệt {selectedRequests.length} yêu cầu
          </button>
        )}
      </div>

      {/* Request list */}
      <div className="space-y-3">
        {requests.map((request) => (
          <div
            key={request.id}
            className="bg-white border rounded-lg p-4 flex items-center justify-between hover:shadow-md transition-shadow"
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
                  {!classroomId && <span className="text-blue-600">Lớp: {request.classroomName} • </span>}
                  <span>Gửi lúc: {formatDate(request.createdAt)}</span>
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
                {processingId === request.id ? '...' : '✓'} Duyệt
              </button>
              <button
                onClick={() => openRejectModal(request)}
                disabled={processingId === request.id}
                className="px-4 py-2 bg-red-100 text-red-600 rounded-lg hover:bg-red-200 disabled:opacity-50 flex items-center gap-1"
              >
                ✕ Từ chối
              </button>
            </div>
          </div>
        ))}
      </div>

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

export default EnrollmentRequestsTab;
