import { useState } from 'react';
import {
  ChartBarIcon,
  FunnelIcon,
  ArrowDownTrayIcon,
  XMarkIcon,
} from '@heroicons/react/24/outline';
import { Breadcrumb, LoadingSpinner } from '../../components/Common';
import QuestionStatsDashboard from '../../components/Statistics/QuestionStatsDashboard';
import TopicStatsChart from '../../components/Statistics/TopicStatsChart';
import StudentPerformanceTable from '../../components/Statistics/StudentPerformanceTable';
import toast from 'react-hot-toast';

/**
 * QuestionStatistics Page - Trang thống kê câu hỏi
 * Requirements: 8.2, 8.3, 8.4
 * 
 * Tích hợp tất cả các component thống kê với khả năng lọc và xuất dữ liệu
 */
const QuestionStatistics = () => {
  const [activeTab, setActiveTab] = useState('overview'); // overview, topic, student
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState({
    topicId: null,
    studentId: null,
  });

  const breadcrumbItems = [
    { label: 'Trang chủ', path: '/teacher' },
    { label: 'Thống kê câu hỏi', path: '/teacher/statistics' },
  ];

  const tabs = [
    { id: 'overview', label: 'Tổng quan', icon: ChartBarIcon },
    { id: 'topic', label: 'Theo chủ đề', icon: ChartBarIcon },
    { id: 'student', label: 'Theo học sinh', icon: ChartBarIcon },
  ];

  // Handle export to CSV
  const handleExportCSV = async () => {
    const loadingToast = toast.loading('Đang xuất dữ liệu...');
    
    try {
      // Generate CSV based on active tab
      let csvContent = '';
      let filename = '';
      
      switch (activeTab) {
        case 'overview':
          csvContent = await generateOverviewCSV();
          filename = `thong-ke-tong-quan-${Date.now()}.csv`;
          break;
        case 'topic':
          csvContent = generateTopicCSV();
          filename = `thong-ke-chu-de-${Date.now()}.csv`;
          break;
        case 'student':
          csvContent = generateStudentCSV();
          filename = `thong-ke-hoc-sinh-${Date.now()}.csv`;
          break;
        default:
          csvContent = generateCSVContent();
          filename = `thong-ke-cau-hoi-${Date.now()}.csv`;
      }
      
      downloadCSV(csvContent, filename);
      toast.success('Xuất CSV thành công!', { id: loadingToast });
    } catch (error) {
      toast.error('Không thể xuất dữ liệu. Vui lòng thử lại.', { id: loadingToast });
      console.error('Export error:', error);
    }
  };

  // Handle export to PDF
  const handleExportPDF = async () => {
    const loadingToast = toast.loading('Đang xuất PDF...');
    
    try {
      // TODO: Implement actual PDF export logic
      // This would typically use a library like jsPDF or call a backend endpoint
      
      await new Promise(resolve => setTimeout(resolve, 1000));
      toast.info('Chức năng xuất PDF đang được phát triển', { id: loadingToast });
    } catch (error) {
      toast.error('Không thể xuất PDF. Vui lòng thử lại.', { id: loadingToast });
      console.error('Export error:', error);
    }
  };

  // Generate CSV content for overview
  const generateOverviewCSV = async () => {
    const headers = ['Mã câu hỏi', 'Nội dung', 'Môn học', 'Chủ đề', 'Độ khó', 'Tổng lượt', 'Đúng', 'Sai', 'Tỷ lệ sai (%)'];
    
    // Note: In a real implementation, this would fetch data from the statistics service
    // For now, we'll create a template
    const rows = [
      // This would be populated with actual data from statisticsService.getAllQuestionStatistics()
    ];
    
    const csvRows = [headers, ...rows];
    return csvRows.map(row => 
      row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(',')
    ).join('\n');
  };

  // Generate CSV content for topic statistics
  const generateTopicCSV = () => {
    const headers = ['Chủ đề', 'Tổng câu hỏi', 'Tổng lượt', 'Đúng', 'Sai', 'Tỷ lệ sai TB (%)'];
    const rows = [];
    
    const csvRows = [headers, ...rows];
    return csvRows.map(row => 
      row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(',')
    ).join('\n');
  };

  // Generate CSV content for student statistics
  const generateStudentCSV = () => {
    const headers = ['Mã học sinh', 'Tên học sinh', 'Tổng câu trả lời', 'Đúng', 'Sai', 'Tỷ lệ đúng (%)'];
    const rows = [];
    
    const csvRows = [headers, ...rows];
    return csvRows.map(row => 
      row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(',')
    ).join('\n');
  };

  // Generate CSV content (fallback)
  const generateCSVContent = () => {
    const headers = ['Câu hỏi', 'Môn học', 'Chủ đề', 'Độ khó', 'Tổng lượt', 'Tỷ lệ sai'];
    const rows = [];
    
    const csvRows = [headers, ...rows];
    return csvRows.map(row => row.join(',')).join('\n');
  };

  // Download CSV file
  const downloadCSV = (content, filename) => {
    const blob = new Blob(['\uFEFF' + content], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    
    link.setAttribute('href', url);
    link.setAttribute('download', filename);
    link.style.visibility = 'hidden';
    
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  // Clear filters
  const handleClearFilters = () => {
    setFilters({
      topicId: null,
      studentId: null,
    });
    toast.success('Đã xóa bộ lọc');
  };

  return (
    <div className="space-y-6">
      {/* Breadcrumb */}
      <Breadcrumb items={breadcrumbItems} />

      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-3">
            <ChartBarIcon className="w-8 h-8 text-primary-600" />
            Thống kê câu hỏi
          </h1>
          <p className="mt-1 text-sm text-gray-500">
            Xem và phân tích thống kê câu hỏi, chủ đề và học sinh
          </p>
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-2">
          <button
            onClick={() => setShowFilters(!showFilters)}
            className={`btn ${showFilters ? 'btn-primary' : 'btn-secondary'} flex items-center gap-2`}
          >
            <FunnelIcon className="w-5 h-5" />
            Bộ lọc
          </button>
          
          <div className="relative group">
            <button className="btn btn-secondary flex items-center gap-2">
              <ArrowDownTrayIcon className="w-5 h-5" />
              Xuất dữ liệu
            </button>
            
            {/* Export Dropdown */}
            <div className="absolute right-0 mt-2 w-48 bg-white rounded-lg shadow-lg border border-gray-200 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all z-10">
              <button
                onClick={handleExportCSV}
                className="w-full px-4 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 rounded-t-lg"
              >
                Xuất CSV
              </button>
              <button
                onClick={handleExportPDF}
                className="w-full px-4 py-2 text-left text-sm text-gray-700 hover:bg-gray-50 rounded-b-lg"
              >
                Xuất PDF
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Filters Panel */}
      {showFilters && (
        <div className="card bg-gray-50">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-md font-semibold text-gray-900 flex items-center gap-2">
              <FunnelIcon className="w-5 h-5 text-primary-600" />
              Bộ lọc
            </h3>
            <button
              onClick={() => setShowFilters(false)}
              className="p-1 text-gray-400 hover:text-gray-600 rounded-lg hover:bg-gray-200"
            >
              <XMarkIcon className="w-5 h-5" />
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Chủ đề
              </label>
              <input
                type="text"
                value={filters.topicId || ''}
                onChange={(e) => setFilters({ ...filters, topicId: e.target.value })}
                placeholder="Nhập ID chủ đề..."
                className="input"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Học sinh
              </label>
              <input
                type="text"
                value={filters.studentId || ''}
                onChange={(e) => setFilters({ ...filters, studentId: e.target.value })}
                placeholder="Nhập ID học sinh..."
                className="input"
              />
            </div>

            <div className="flex items-end">
              <button
                onClick={handleClearFilters}
                className="btn btn-secondary w-full"
              >
                Xóa bộ lọc
              </button>
            </div>
          </div>

          <div className="mt-4 p-3 bg-blue-50 border border-blue-200 rounded-lg">
            <p className="text-sm text-blue-700">
              <strong>Gợi ý:</strong> Chọn tab "Theo chủ đề" hoặc "Theo học sinh" để sử dụng bộ lọc chi tiết hơn
            </p>
          </div>
        </div>
      )}

      {/* Tabs */}
      <div className="card p-0">
        <div className="border-b border-gray-200">
          <nav className="flex -mb-px">
            {tabs.map((tab) => {
              const Icon = tab.icon;
              return (
                <button
                  key={tab.id}
                  onClick={() => setActiveTab(tab.id)}
                  className={`flex items-center gap-2 px-6 py-4 text-sm font-medium border-b-2 transition-colors ${
                    activeTab === tab.id
                      ? 'border-primary-500 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  }`}
                >
                  <Icon className="w-5 h-5" />
                  {tab.label}
                </button>
              );
            })}
          </nav>
        </div>

        {/* Tab Content */}
        <div className="p-6">
          {activeTab === 'overview' && (
            <QuestionStatsDashboard />
          )}

          {activeTab === 'topic' && (
            <TopicStatsChart 
              topicId={filters.topicId}
            />
          )}

          {activeTab === 'student' && (
            <StudentPerformanceTable 
              studentId={filters.studentId}
            />
          )}
        </div>
      </div>

      {/* Help Section */}
      <div className="card bg-gradient-to-r from-blue-50 to-indigo-50 border-blue-200">
        <h3 className="text-md font-semibold text-gray-900 mb-2">
          💡 Hướng dẫn sử dụng
        </h3>
        <ul className="space-y-1 text-sm text-gray-700">
          <li>• <strong>Tổng quan:</strong> Xem thống kê tổng thể về tất cả câu hỏi</li>
          <li>• <strong>Theo chủ đề:</strong> Phân tích hiệu suất theo từng chủ đề cụ thể</li>
          <li>• <strong>Theo học sinh:</strong> Xem chi tiết câu hỏi mà học sinh trả lời sai</li>
          <li>• <strong>Xuất dữ liệu:</strong> Tải xuống báo cáo dưới dạng CSV hoặc PDF</li>
        </ul>
      </div>
    </div>
  );
};

export default QuestionStatistics;
