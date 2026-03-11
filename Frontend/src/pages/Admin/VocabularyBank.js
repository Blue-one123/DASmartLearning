import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import LevelManagement from '../../components/Vocabulary/LevelManagement';
import TopicManagement from '../../components/Vocabulary/TopicManagement';
import VocabularyList from '../../components/Vocabulary/VocabularyList';
import PracticeTypeManagement from '../../components/Vocabulary/PracticeTypeManagement';
import PracticeTemplateConfig from '../../components/Vocabulary/PracticeTemplateConfig';
import VocabularyStatistics from '../../components/Vocabulary/VocabularyStatistics';

const VocabularyBank = () => {
  const [activeTab, setActiveTab] = useState('levels');
  const navigate = useNavigate();

  const tabs = [
    { id: 'levels', label: 'Cấp độ', icon: '📊' },
    { id: 'topics', label: 'Chủ đề', icon: '📚' },
    { id: 'vocabulary', label: 'Từ vựng', icon: '📖' },
    { id: 'practice-types', label: 'Loại bài tập', icon: '✏️' },
    { id: 'templates', label: 'Mẫu bài tập', icon: '⚙️' },
    { id: 'statistics', label: 'Thống kê', icon: '📈' }
  ];

  const renderTabContent = () => {
    switch (activeTab) {
      case 'levels':
        return <LevelManagement />;
      case 'topics':
        return <TopicManagement />;
      case 'vocabulary':
        return <VocabularyList />;
      case 'practice-types':
        return <PracticeTypeManagement />;
      case 'templates':
        return <PracticeTemplateConfig />;
      case 'statistics':
        return <VocabularyStatistics />;
      default:
        return <LevelManagement />;
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <div className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center py-6">
            <div>
              <h1 className="text-3xl font-bold text-gray-900">
                Ngân hàng Từ vựng
              </h1>
              <p className="mt-1 text-sm text-gray-500">
                Quản lý cấp độ, chủ đề, từ vựng và mẫu bài tập
              </p>
            </div>
            <button
              onClick={() => navigate('/admin/dashboard')}
              className="inline-flex items-center px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              <svg className="mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18" />
              </svg>
              Quay lại Dashboard
            </button>
          </div>
        </div>
      </div>

      {/* Tab Navigation */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-6">
        <div className="bg-white rounded-lg shadow">
          <div className="border-b border-gray-200">
            <nav className="-mb-px flex space-x-8 px-6" aria-label="Tabs">
              {tabs.map((tab) => (
                <button
                  key={tab.id}
                  onClick={() => setActiveTab(tab.id)}
                  className={`
                    ${activeTab === tab.id
                      ? 'border-blue-500 text-blue-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                    }
                    whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm flex items-center
                  `}
                >
                  <span className="mr-2">{tab.icon}</span>
                  {tab.label}
                </button>
              ))}
            </nav>
          </div>

          {/* Tab Content */}
          <div className="p-6">
            {renderTabContent()}
          </div>
        </div>
      </div>
    </div>
  );
};

export default VocabularyBank;
