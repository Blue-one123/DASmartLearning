import { useState, useEffect, useCallback } from 'react';
import {
  PlayIcon,
  ClockIcon,
  EyeIcon,
  MagnifyingGlassIcon,
  BookOpenIcon,
  AcademicCapIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import lessonService from '../../services/lessonService';
import subjectService from '../../services/subjectService';

const Lessons = () => {
  const [lessons, setLessons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  
  // Filters
  const [subjectId, setSubjectId] = useState('');
  const [topicId, setTopicId] = useState('');
  
  // Pagination
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  
  // Video player
  const [selectedLesson, setSelectedLesson] = useState(null);

  const loadSubjects = async () => {
    try {
      const response = await subjectService.getAllSubjects();
      setSubjects(response.data || response || []);
    } catch (error) {
      console.error('Error loading subjects:', error);
    }
  };

  const loadTopics = async (subId) => {
    if (!subId) {
      setTopics([]);
      return;
    }
    try {
      const response = await subjectService.getSubjectTopics(subId);
      setTopics(response.data || response || []);
    } catch (error) {
      setTopics([]);
    }
  };

  const loadLessons = useCallback(async () => {
    setLoading(true);
    try {
      const params = {
        subjectId: subjectId || undefined,
        topicId: topicId || undefined,
        page: currentPage,
        size: 12,
      };
      const response = await lessonService.getPublishedLessons(params);
      const data = response.data || response;
      if (data.content) {
        setLessons(data.content);
        setTotalPages(data.totalPages || 0);
      } else {
        setLessons(Array.isArray(data) ? data : []);
      }
    } catch (error) {
      toast.error('Không thể tải danh sách bài giảng');
    } finally {
      setLoading(false);
    }
  }, [subjectId, topicId, currentPage]);

  useEffect(() => {
    loadSubjects();
  }, []);

  useEffect(() => {
    loadLessons();
  }, [loadLessons]);

  useEffect(() => {
    loadTopics(subjectId);
  }, [subjectId]);

  const handleWatchLesson = async (lesson) => {
    setSelectedLesson(lesson);
    try {
      await lessonService.incrementViewCount(lesson.id);
    } catch (error) {
      // Ignore view count errors
    }
  };

  const getEmbedUrl = (url) => {
    if (!url) return null;
    // YouTube
    const ytMatch = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/|youtube\.com\/embed\/)([^&\s]+)/);
    if (ytMatch) return `https://www.youtube.com/embed/${ytMatch[1]}`;
    // Vimeo
    const vimeoMatch = url.match(/vimeo\.com\/(\d+)/);
    if (vimeoMatch) return `https://player.vimeo.com/video/${vimeoMatch[1]}`;
    // Direct video URL
    return url;
  };

  const formatDuration = (minutes) => {
    if (!minutes) return '--';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return h > 0 ? `${h}h ${m}m` : `${m} phút`;
  };


  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Bài giảng</h1>
        <p className="text-gray-500 mt-1">Xem video bài giảng từ giáo viên</p>
      </div>

      {/* Filters */}
      <div className="card">
        <div className="flex flex-wrap gap-4">
          <div className="w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Môn học</label>
            <select
              value={subjectId}
              onChange={(e) => { setSubjectId(e.target.value); setTopicId(''); setCurrentPage(0); }}
              className="w-full px-3 py-2 border rounded-lg"
            >
              <option value="">Tất cả môn học</option>
              {subjects.map((s) => (
                <option key={s.id} value={s.id}>{s.name}</option>
              ))}
            </select>
          </div>
          <div className="w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Chủ đề</label>
            <select
              value={topicId}
              onChange={(e) => { setTopicId(e.target.value); setCurrentPage(0); }}
              disabled={!subjectId}
              className="w-full px-3 py-2 border rounded-lg disabled:bg-gray-100"
            >
              <option value="">Tất cả chủ đề</option>
              {topics.map((t) => (
                <option key={t.id} value={t.id}>{t.name}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Video Player Modal */}
      {selectedLesson && (
        <div className="fixed inset-0 bg-black bg-opacity-75 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg w-full max-w-4xl max-h-[90vh] overflow-hidden">
            <div className="p-4 border-b flex justify-between items-center">
              <h3 className="text-lg font-semibold truncate">{selectedLesson.title}</h3>
              <button onClick={() => setSelectedLesson(null)} className="text-gray-500 hover:text-gray-700 text-2xl">✕</button>
            </div>
            <div className="aspect-video bg-black">
              {getEmbedUrl(selectedLesson.videoUrl)?.includes('embed') || getEmbedUrl(selectedLesson.videoUrl)?.includes('player') ? (
                <iframe
                  src={getEmbedUrl(selectedLesson.videoUrl)}
                  className="w-full h-full"
                  allowFullScreen
                  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                />
              ) : (
                <video src={selectedLesson.videoUrl} controls className="w-full h-full" />
              )}
            </div>
            <div className="p-4">
              <div className="flex flex-wrap gap-4 text-sm text-gray-500 mb-3">
                <span className="flex items-center gap-1">
                  <BookOpenIcon className="w-4 h-4" />
                  {selectedLesson.subjectName}
                </span>
                {selectedLesson.topicName && (
                  <span>• {selectedLesson.topicName}</span>
                )}
                <span className="flex items-center gap-1">
                  <ClockIcon className="w-4 h-4" />
                  {formatDuration(selectedLesson.durationMinutes)}
                </span>
                <span className="flex items-center gap-1">
                  <EyeIcon className="w-4 h-4" />
                  {selectedLesson.viewCount || 0} lượt xem
                </span>
                <span>Giảng viên: {selectedLesson.createdByName}</span>
              </div>
              {selectedLesson.description && (
                <p className="text-gray-600">{selectedLesson.description}</p>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Lessons Grid */}
      {loading ? (
        <div className="flex justify-center py-12">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
        </div>
      ) : lessons.length === 0 ? (
        <div className="text-center py-12 bg-gray-50 rounded-lg">
          <AcademicCapIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <h3 className="text-lg font-medium text-gray-900">Chưa có bài giảng nào</h3>
          <p className="text-gray-500 mt-1">Các bài giảng sẽ xuất hiện ở đây khi giáo viên đăng tải</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {lessons.map((lesson) => (
            <div
              key={lesson.id}
              onClick={() => handleWatchLesson(lesson)}
              className="card cursor-pointer hover:shadow-lg transition-shadow group"
            >
              {/* Thumbnail */}
              <div className="relative aspect-video bg-gray-200 rounded-lg overflow-hidden mb-3">
                {lesson.thumbnailUrl ? (
                  <img src={lesson.thumbnailUrl} alt="" className="w-full h-full object-cover" />
                ) : (
                  <div className="w-full h-full flex items-center justify-center bg-gradient-to-br from-primary-500 to-primary-700">
                    <PlayIcon className="w-12 h-12 text-white" />
                  </div>
                )}
                <div className="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-30 transition-all flex items-center justify-center">
                  <PlayIcon className="w-16 h-16 text-white opacity-0 group-hover:opacity-100 transition-opacity" />
                </div>
                {lesson.durationMinutes && (
                  <span className="absolute bottom-2 right-2 bg-black bg-opacity-75 text-white text-xs px-2 py-1 rounded">
                    {formatDuration(lesson.durationMinutes)}
                  </span>
                )}
              </div>

              {/* Info */}
              <h3 className="font-medium text-gray-900 line-clamp-2 mb-2">{lesson.title}</h3>
              <div className="text-sm text-gray-500 space-y-1">
                <p>{lesson.subjectName}</p>
                <div className="flex items-center gap-3">
                  <span className="flex items-center gap-1">
                    <EyeIcon className="w-4 h-4" />
                    {lesson.viewCount || 0}
                  </span>
                  <span>{lesson.createdByName}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-2">
          {Array.from({ length: totalPages }, (_, i) => (
            <button
              key={i}
              onClick={() => setCurrentPage(i)}
              className={`px-3 py-1 rounded ${currentPage === i ? 'bg-primary-600 text-white' : 'bg-gray-100 hover:bg-gray-200'}`}
            >
              {i + 1}
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

export default Lessons;
