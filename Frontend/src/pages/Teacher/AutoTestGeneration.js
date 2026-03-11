import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  RocketLaunchIcon,
  ArrowLeftIcon,
  CheckCircleIcon
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import TestCriteriaForm from '../../components/TestGeneration/TestCriteriaForm';
import QuestionSelectionPreview from '../../components/TestGeneration/QuestionSelectionPreview';
import api from '../../config/api';
import teacherService from '../../services/teacherService';

/**
 * AutoTestGeneration - Page tạo đề tự động
 * Requirements: 9.1, 9.2, 9.3, 9.4, 9.5
 * 
 * This page allows teachers to:
 * - Specify test generation criteria
 * - Preview available questions
 * - Handle insufficient questions error
 * - Create test automatically
 */
const AutoTestGeneration = () => {
  const navigate = useNavigate();
  
  // Form state
  const [criteria, setCriteria] = useState({
    subjectId: '',
    topicIds: [],
    totalQuestions: 20,
    difficultyDistribution: {
      EASY: 30,
      MEDIUM: 50,
      HARD: 20
    },
    cognitiveLevelDistribution: {
      REMEMBER: 25,
      UNDERSTAND: 35,
      APPLY: 25,
      ANALYZE: 15
    },
    excludeUsedQuestions: true
  });

  // UI state
  const [loading, setLoading] = useState(false);
  const [previewLoading, setPreviewLoading] = useState(false);
  const [previewResult, setPreviewResult] = useState(null);
  const [errors, setErrors] = useState({});
  const [showConfirmDialog, setShowConfirmDialog] = useState(false);

  /**
   * Handle preview functionality
   * Requirements: 9.2, 9.3
   * Validates: Property 41 - Truy xuất câu hỏi theo tiêu chí
   */
  const handlePreview = async (criteriaData) => {
    setPreviewLoading(true);
    setErrors({});
    const loadingToast = toast.loading('Đang kiểm tra câu hỏi có sẵn...');
    
    try {
      const response = await api.post('/test-generation/preview', criteriaData);
      
      if (response.data.success) {
        setPreviewResult(response.data.data);
        
        // Show appropriate toast based on result
        if (response.data.data.success) {
          toast.success('Đủ câu hỏi để tạo đề!', { id: loadingToast });
        } else {
          toast('Không đủ câu hỏi. Vui lòng xem đề xuất.', { 
            id: loadingToast,
            icon: '⚠️',
            style: { background: '#FEF3C7', color: '#92400E' }
          });
        }
      }
    } catch (error) {
      console.error('Preview error:', error);
      
      // Handle insufficient questions error
      // Requirements: 9.3
      if (error.response?.status === 400) {
        const errorData = error.response.data;
        
        if (errorData.error?.code === 'INSUFFICIENT_QUESTIONS') {
          setPreviewResult({
            success: false,
            message: errorData.error.message || 'Không đủ câu hỏi',
            totalQuestionsRequested: criteriaData.totalQuestions,
            totalQuestionsSelected: errorData.error.details?.availableQuestions || 0,
            totalAvailableQuestions: errorData.error.details?.availableQuestions || 0,
            suggestions: errorData.error.details?.suggestions || [
              'Giảm số lượng câu hỏi yêu cầu',
              'Điều chỉnh phân bổ độ khó',
              'Chọn thêm chủ đề khác',
              'Bỏ chọn "Loại trừ câu hỏi đã sử dụng"'
            ]
          });
          toast.error('Không đủ câu hỏi để tạo đề', { id: loadingToast });
        } else {
          setErrors(errorData.error?.details || {});
          toast.error(errorData.error?.message || 'Dữ liệu không hợp lệ', { id: loadingToast });
        }
      } else {
        toast.error('Không thể xem trước câu hỏi. Vui lòng thử lại.', { id: loadingToast });
      }
    } finally {
      setPreviewLoading(false);
    }
  };

  /**
   * Handle test creation
   * Requirements: 9.1, 9.2, 9.4, 9.5
   * Validates: Property 40, 41, 42, 43
   */
  const handleCreateTest = async (criteriaData) => {
    setLoading(true);
    setErrors({});
    const loadingToast = toast.loading('Đang tạo đề tự động...');
    
    try {
      const response = await api.post('/test-generation/auto', criteriaData);
      
      if (response.data.success) {
        const result = response.data.data;
        
        if (result.success) {
          toast.success('Tạo đề tự động thành công!', { id: loadingToast });
          
          // Show confirmation dialog with result
          setPreviewResult(result);
          setShowConfirmDialog(true);
        } else {
          // Partial success or insufficient questions
          toast(result.message || 'Không thể tạo đề hoàn chỉnh', { 
            id: loadingToast,
            icon: '⚠️',
            style: { background: '#FEF3C7', color: '#92400E' }
          });
          setPreviewResult(result);
        }
      }
    } catch (error) {
      console.error('Create test error:', error);
      
      // Handle insufficient questions error
      // Requirements: 9.3
      if (error.response?.status === 400) {
        const errorData = error.response.data;
        
        if (errorData.error?.code === 'INSUFFICIENT_QUESTIONS') {
          toast.error('Không đủ câu hỏi để tạo đề', { id: loadingToast });
          setPreviewResult({
            success: false,
            message: errorData.error.message || 'Không đủ câu hỏi',
            totalQuestionsRequested: criteriaData.totalQuestions,
            totalQuestionsSelected: errorData.error.details?.availableQuestions || 0,
            totalAvailableQuestions: errorData.error.details?.availableQuestions || 0,
            suggestions: errorData.error.details?.suggestions || []
          });
        } else {
          setErrors(errorData.error?.details || {});
          toast.error(errorData.error?.message || 'Dữ liệu không hợp lệ', { id: loadingToast });
        }
      } else {
        toast.error('Không thể tạo đề. Vui lòng thử lại.', { id: loadingToast });
      }
    } finally {
      setLoading(false);
    }
  };

  /**
   * Confirm and save the generated test
   */
  const handleConfirmTest = async () => {
    const loadingToast = toast.loading('Đang lưu bài kiểm tra...');
    
    try {
      // Get question IDs from selected questions
      const questionIds = previewResult.selectedQuestions?.map(q => q.id) || [];
      
      if (questionIds.length === 0) {
        toast.error('Không có câu hỏi nào được chọn', { id: loadingToast });
        return;
      }
      
      // Calculate total points (10 points per question by default)
      const totalPoints = questionIds.length * 10;
      
      // Create test data
      const testData = {
        title: `Bài kiểm tra tự động - ${new Date().toLocaleDateString('vi-VN')}`,
        description: `Đề thi được tạo tự động với ${questionIds.length} câu hỏi`,
        subjectId: criteria.subjectId,
        duration: Math.max(questionIds.length * 2, 30), // 2 minutes per question, minimum 30 minutes
        totalPoints: totalPoints,
        questionIds: questionIds,
        isAIGenerated: true,
        status: 'DRAFT'
      };
      
      await teacherService.createTest(testData);
      
      toast.success('Đề thi đã được lưu thành công!', { id: loadingToast });
      navigate('/teacher/tests');
    } catch (error) {
      console.error('Error saving test:', error);
      toast.error(error.userMessage || 'Không thể lưu bài kiểm tra. Vui lòng thử lại.', { id: loadingToast });
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate('/teacher/tests')}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeftIcon className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <div className="flex items-center gap-3">
              <div className="p-2 bg-purple-100 rounded-lg">
                <RocketLaunchIcon className="w-6 h-6 text-purple-600" />
              </div>
              <h1 className="text-3xl font-bold text-gray-900">
                Tạo đề tự động
              </h1>
            </div>
            <p className="text-gray-600 mt-1">
              Hệ thống sẽ tự động chọn câu hỏi phù hợp dựa trên tiêu chí của bạn
            </p>
          </div>
        </div>
      </div>

      {/* Main Content */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Left Column - Criteria Form */}
        <div className="bg-white rounded-lg border border-gray-200 p-6">
          <TestCriteriaForm
            criteria={criteria}
            onChange={setCriteria}
            onSubmit={handleCreateTest}
            onPreview={handlePreview}
            loading={loading}
            errors={errors}
          />
        </div>

        {/* Right Column - Preview */}
        <div className="space-y-6">
          {/* Instructions */}
          {!previewResult && !previewLoading && (
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-6">
              <h3 className="font-semibold text-blue-900 mb-3">
                Hướng dẫn sử dụng
              </h3>
              <ol className="space-y-2 text-sm text-blue-800">
                <li className="flex items-start gap-2">
                  <span className="font-semibold">1.</span>
                  <span>Chọn môn học và số lượng câu hỏi cần tạo</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-semibold">2.</span>
                  <span>Điều chỉnh phân bổ độ khó và mức độ tư duy (tổng phải bằng 100%)</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-semibold">3.</span>
                  <span>Nhấn "Xem trước" để kiểm tra câu hỏi có sẵn</span>
                </li>
                <li className="flex items-start gap-2">
                  <span className="font-semibold">4.</span>
                  <span>Nhấn "Tạo đề tự động" để hoàn tất</span>
                </li>
              </ol>
            </div>
          )}

          {/* Preview Result */}
          <QuestionSelectionPreview
            result={previewResult}
            loading={previewLoading}
          />
        </div>
      </div>

      {/* Confirmation Dialog */}
      {showConfirmDialog && previewResult?.success && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg max-w-2xl w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-gray-200">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-green-100 rounded-lg">
                  <CheckCircleIcon className="w-6 h-6 text-green-600" />
                </div>
                <div>
                  <h3 className="text-xl font-bold text-gray-900">
                    Tạo đề thành công!
                  </h3>
                  <p className="text-sm text-gray-600 mt-1">
                    Đã chọn {previewResult.totalQuestionsSelected} câu hỏi theo tiêu chí
                  </p>
                </div>
              </div>
            </div>

            <div className="p-6">
              <QuestionSelectionPreview result={previewResult} />
            </div>

            <div className="p-6 border-t border-gray-200 flex items-center gap-3">
              <button
                onClick={() => setShowConfirmDialog(false)}
                className="flex-1 px-4 py-2.5 border border-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-50 transition-colors"
              >
                Điều chỉnh lại
              </button>
              <button
                onClick={handleConfirmTest}
                className="flex-1 px-4 py-2.5 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors"
              >
                Xác nhận và lưu
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AutoTestGeneration;
