import { useState, useEffect } from 'react';
import {
  TrophyIcon,
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import LeaderboardItem from './LeaderboardItem';
import SkeletonLoader from '../Common/SkeletonLoader';

const LeaderboardTab = ({ classroomId }) => {
  const [leaderboard, setLeaderboard] = useState([]);
  const [loading, setLoading] = useState(true);
  const [period, setPeriod] = useState('all');

  useEffect(() => {
    if (classroomId) {
      fetchLeaderboard();
    }
  }, [classroomId, period]);

  const fetchLeaderboard = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getLeaderboard(classroomId, period);
      setLeaderboard(response.data || []);
    } catch (error) {
      console.error('Error fetching leaderboard:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể tải bảng xếp hạng';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy lớp học';
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền xem bảng xếp hạng của lớp này';
      } else if (error.response?.status === 400) {
        errorMessage = error.response.data?.message || 'Tham số không hợp lệ';
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };



  if (loading) {
    return (
      <div className="space-y-6">
        {/* Header Skeleton */}
        <div className="flex items-center justify-between">
          <div className="skeleton h-7 w-40 rounded"></div>
          <div className="skeleton h-10 w-32 rounded-lg"></div>
        </div>
        {/* Podium Skeleton */}
        <div className="grid grid-cols-3 gap-4 mb-8">
          <div className="flex flex-col items-center pt-8 animate-pulse">
            <div className="skeleton h-16 w-16 rounded-full"></div>
            <div className="skeleton h-5 w-24 rounded mt-2"></div>
            <div className="skeleton h-4 w-16 rounded mt-1"></div>
          </div>
          <div className="flex flex-col items-center animate-pulse">
            <div className="skeleton h-8 w-8 rounded mb-2"></div>
            <div className="skeleton h-20 w-20 rounded-full"></div>
            <div className="skeleton h-5 w-28 rounded mt-2"></div>
            <div className="skeleton h-4 w-20 rounded mt-1"></div>
          </div>
          <div className="flex flex-col items-center pt-8 animate-pulse">
            <div className="skeleton h-16 w-16 rounded-full"></div>
            <div className="skeleton h-5 w-24 rounded mt-2"></div>
            <div className="skeleton h-4 w-16 rounded mt-1"></div>
          </div>
        </div>
        {/* List Skeleton */}
        <div className="space-y-2">
          <SkeletonLoader type="leaderboard-item" count={5} />
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Period Filter */}
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-bold text-gray-900">Bảng xếp hạng</h2>
        <select
          value={period}
          onChange={(e) => setPeriod(e.target.value)}
          className="input-field w-auto"
        >
          <option value="week">Tuần này</option>
          <option value="month">Tháng này</option>
          <option value="all">Tất cả</option>
        </select>
      </div>

      {/* Top 3 Podium */}
      {leaderboard.length >= 3 && (
        <div className="grid grid-cols-3 gap-4 mb-8">
          {/* 2nd Place */}
          <div className="flex flex-col items-center pt-8">
            <div className="relative">
              <div className="w-16 h-16 bg-gray-200 rounded-full flex items-center justify-center">
                <span className="text-2xl font-bold text-gray-600">
                  {leaderboard[1]?.fullName?.charAt(0) || '?'}
                </span>
              </div>
              <div className="absolute -top-2 -right-2 w-8 h-8 bg-gray-400 rounded-full flex items-center justify-center border-2 border-white">
                <span className="text-white font-bold text-sm">2</span>
              </div>
            </div>
            <p className="mt-2 font-semibold text-gray-900 text-center truncate w-full">
              {leaderboard[1]?.fullName}
            </p>
            <p className="text-sm text-gray-500">{leaderboard[1]?.totalXP} XP</p>
          </div>

          {/* 1st Place */}
          <div className="flex flex-col items-center">
            <TrophyIcon className="w-8 h-8 text-yellow-500 mb-2" />
            <div className="relative">
              <div className="w-20 h-20 bg-yellow-100 rounded-full flex items-center justify-center border-4 border-yellow-400">
                <span className="text-3xl font-bold text-yellow-600">
                  {leaderboard[0]?.fullName?.charAt(0) || '?'}
                </span>
              </div>
              <div className="absolute -top-2 -right-2 w-10 h-10 bg-yellow-500 rounded-full flex items-center justify-center border-2 border-white">
                <span className="text-white font-bold">1</span>
              </div>
            </div>
            <p className="mt-2 font-bold text-gray-900 text-center truncate w-full">
              {leaderboard[0]?.fullName}
            </p>
            <p className="text-sm text-yellow-600 font-semibold">
              {leaderboard[0]?.totalXP} XP
            </p>
          </div>

          {/* 3rd Place */}
          <div className="flex flex-col items-center pt-8">
            <div className="relative">
              <div className="w-16 h-16 bg-orange-100 rounded-full flex items-center justify-center">
                <span className="text-2xl font-bold text-orange-600">
                  {leaderboard[2]?.fullName?.charAt(0) || '?'}
                </span>
              </div>
              <div className="absolute -top-2 -right-2 w-8 h-8 bg-orange-600 rounded-full flex items-center justify-center border-2 border-white">
                <span className="text-white font-bold text-sm">3</span>
              </div>
            </div>
            <p className="mt-2 font-semibold text-gray-900 text-center truncate w-full">
              {leaderboard[2]?.fullName}
            </p>
            <p className="text-sm text-gray-500">{leaderboard[2]?.totalXP} XP</p>
          </div>
        </div>
      )}

      {/* Full Leaderboard List */}
      {leaderboard.length > 0 ? (
        <div className="space-y-2">
          {leaderboard.map((student) => (
            <LeaderboardItem key={student.studentId} student={student} />
          ))}
        </div>
      ) : (
        <div className="text-center py-12">
          <TrophyIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <p className="text-gray-500">Chưa có dữ liệu xếp hạng</p>
        </div>
      )}
    </div>
  );
};

export default LeaderboardTab;
