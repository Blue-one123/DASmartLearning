import React, { useState, useRef } from 'react';
import { CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/solid';
import { SpeakerWaveIcon, PlayIcon } from '@heroicons/react/24/outline';

const ListenWriteQuestion = ({ question, onAnswer }) => {
  const [userAnswer, setUserAnswer] = useState('');
  const [showFeedback, setShowFeedback] = useState(false);
  const [isCorrect, setIsCorrect] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const audioRef = useRef(null);

  const playAudio = () => {
    if (audioRef.current && question.vocabulary.audioUrl) {
      setIsPlaying(true);
      audioRef.current.play()
        .catch((error) => {
          console.error('Error playing audio:', error);
          setIsPlaying(false);
        });
    }
  };

  const handleAudioEnded = () => {
    setIsPlaying(false);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!userAnswer.trim() || showFeedback) return;

    // Check answer (case-insensitive)
    const correct = userAnswer.trim().toLowerCase() === question.vocabulary.word.toLowerCase();
    setIsCorrect(correct);
    setShowFeedback(true);

    // Wait for feedback, then submit
    setTimeout(() => {
      onAnswer(userAnswer.trim());
    }, 2000);
  };

  const getQuestionText = () => {
    if (question.type === 'LISTEN_WRITE') {
      return 'Nghe và viết lại từ bạn nghe được';
    } else if (question.type === 'FILL_BLANK') {
      return question.hint || 'Điền từ vào chỗ trống';
    }
    return 'Nhập câu trả lời';
  };

  return (
    <div className="card">
      {/* Question Header */}
      <div className="mb-6">
        <div className="inline-block px-3 py-1 bg-blue-100 text-blue-700 rounded-full text-sm font-medium mb-4">
          {question.type === 'LISTEN_WRITE' && 'Nghe và viết'}
          {question.type === 'FILL_BLANK' && 'Điền từ'}
        </div>
        
        <h2 className="text-2xl font-bold text-gray-900 mb-4">
          {getQuestionText()}
        </h2>
      </div>

      {/* Audio Player for LISTEN_WRITE */}
      {question.type === 'LISTEN_WRITE' && question.vocabulary.audioUrl && (
        <div className="mb-6 p-8 bg-gradient-to-br from-blue-50 to-purple-50 rounded-lg">
          <div className="flex flex-col items-center space-y-4">
            <SpeakerWaveIcon className="w-16 h-16 text-blue-600" />
            <button
              onClick={playAudio}
              disabled={isPlaying}
              className={`flex items-center space-x-2 px-8 py-4 rounded-full transition-all text-lg font-medium ${
                isPlaying
                  ? 'bg-gray-300 cursor-not-allowed'
                  : 'bg-blue-500 hover:bg-blue-600 text-white shadow-lg hover:shadow-xl'
              }`}
            >
              {isPlaying ? (
                <>
                  <SpeakerWaveIcon className="w-6 h-6 animate-pulse" />
                  <span>Đang phát...</span>
                </>
              ) : (
                <>
                  <PlayIcon className="w-6 h-6" />
                  <span>Nghe phát âm</span>
                </>
              )}
            </button>
            <audio
              ref={audioRef}
              src={question.vocabulary.audioUrl}
              onEnded={handleAudioEnded}
              onError={() => setIsPlaying(false)}
            />
            <p className="text-sm text-gray-600">
              Bạn có thể nghe lại nhiều lần
            </p>
          </div>
        </div>
      )}

      {/* Hint for FILL_BLANK */}
      {question.type === 'FILL_BLANK' && question.hint && (
        <div className="mb-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
          <div className="flex items-start space-x-2">
            <div className="text-xl">💡</div>
            <div>
              <div className="font-semibold text-gray-900 mb-1">Gợi ý:</div>
              <div className="text-gray-700">{question.hint}</div>
            </div>
          </div>
        </div>
      )}

      {/* Answer Input */}
      <form onSubmit={handleSubmit} className="mb-6">
        <div className="mb-4">
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Câu trả lời của bạn
          </label>
          <input
            type="text"
            value={userAnswer}
            onChange={(e) => setUserAnswer(e.target.value)}
            disabled={showFeedback}
            placeholder="Nhập từ..."
            className={`w-full px-4 py-3 border-2 rounded-lg text-lg focus:outline-none focus:ring-2 ${
              showFeedback
                ? isCorrect
                  ? 'border-green-500 bg-green-50'
                  : 'border-red-500 bg-red-50'
                : 'border-gray-300 focus:border-primary-500 focus:ring-primary-200'
            }`}
            autoFocus
          />
        </div>
        
        <button
          type="submit"
          disabled={!userAnswer.trim() || showFeedback}
          className="btn-primary w-full py-3 text-lg disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {showFeedback ? 'Đã gửi' : 'Gửi câu trả lời'}
        </button>
      </form>

      {/* Feedback */}
      {showFeedback && (
        <div className={`p-4 rounded-lg ${
          isCorrect ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200'
        }`}>
          <div className="flex items-start space-x-3">
            {isCorrect ? (
              <CheckCircleIcon className="w-6 h-6 text-green-600 flex-shrink-0 mt-0.5" />
            ) : (
              <XCircleIcon className="w-6 h-6 text-red-600 flex-shrink-0 mt-0.5" />
            )}
            <div className="flex-1">
              <div className={`font-semibold mb-2 ${
                isCorrect ? 'text-green-900' : 'text-red-900'
              }`}>
                {isCorrect ? 'Chính xác! 🎉' : 'Chưa đúng'}
              </div>
              {!isCorrect && (
                <div className="space-y-2">
                  <div className="text-sm text-gray-700">
                    <span className="font-medium">Câu trả lời của bạn:</span>{' '}
                    <span className="text-red-700">{userAnswer}</span>
                  </div>
                  <div className="text-sm text-gray-700">
                    <span className="font-medium">Đáp án đúng:</span>{' '}
                    <span className="text-green-700 font-semibold">{question.vocabulary.word}</span>
                  </div>
                  {question.vocabulary.meaningVi && (
                    <div className="text-sm text-gray-600">
                      Nghĩa: {question.vocabulary.meaningVi}
                    </div>
                  )}
                  {question.vocabulary.audioUrl && (
                    <button
                      onClick={playAudio}
                      className="text-sm text-blue-600 hover:text-blue-700 flex items-center space-x-1 mt-2"
                    >
                      <SpeakerWaveIcon className="w-4 h-4" />
                      <span>Nghe lại phát âm</span>
                    </button>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ListenWriteQuestion;
