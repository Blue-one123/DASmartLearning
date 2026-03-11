import React, { useState, useRef, useEffect } from 'react';
import { SpeakerWaveIcon, PlayIcon } from '@heroicons/react/24/solid';
import { PhotoIcon } from '@heroicons/react/24/outline';

const WordCard = ({ word }) => {
  const [isPlaying, setIsPlaying] = useState(false);
  const [imageError, setImageError] = useState(false);
  const audioRef = useRef(null);

  useEffect(() => {
    // Auto-play audio when word changes
    if (word?.audioUrl) {
      playAudio();
    }
  }, [word?.id]);

  const playAudio = () => {
    if (audioRef.current && word?.audioUrl) {
      setIsPlaying(true);
      audioRef.current.play()
        .then(() => {
          // Audio played successfully
        })
        .catch((error) => {
          console.error('Error playing audio:', error);
          setIsPlaying(false);
        });
    }
  };

  const handleAudioEnded = () => {
    setIsPlaying(false);
  };

  const handleImageError = () => {
    setImageError(true);
  };

  if (!word) {
    return null;
  }

  return (
    <div className="card">
      {/* Word Image */}
      <div className="mb-4">
        {word.imageUrl && !imageError ? (
          <div className="w-full h-48 bg-gray-100 rounded-lg overflow-hidden">
            <img
              src={word.imageUrl}
              alt={word.word}
              className="w-full h-full object-contain"
              onError={handleImageError}
            />
          </div>
        ) : (
          <div className="w-full h-48 bg-gradient-to-br from-blue-100 to-purple-100 rounded-lg flex items-center justify-center">
            <PhotoIcon className="w-16 h-16 text-gray-400" />
          </div>
        )}
      </div>

      {/* Word Info */}
      <div className="text-center space-y-4">
        {/* English Word */}
        <div>
          <h2 className="text-4xl font-bold text-gray-900 mb-2">
            {word.word}
          </h2>
          {word.phonetic && (
            <p className="text-lg text-gray-600 italic">
              /{word.phonetic}/
            </p>
          )}
        </div>

        {/* Audio Button */}
        {word.audioUrl && (
          <div className="flex justify-center">
            <button
              onClick={playAudio}
              disabled={isPlaying}
              className={`flex items-center space-x-2 px-6 py-3 rounded-full transition-all ${
                isPlaying
                  ? 'bg-gray-300 cursor-not-allowed'
                  : 'bg-blue-500 hover:bg-blue-600 text-white shadow-lg hover:shadow-xl'
              }`}
            >
              {isPlaying ? (
                <>
                  <SpeakerWaveIcon className="w-6 h-6 animate-pulse" />
                  <span className="font-medium">Đang phát...</span>
                </>
              ) : (
                <>
                  <PlayIcon className="w-6 h-6" />
                  <span className="font-medium">Nghe phát âm</span>
                </>
              )}
            </button>
            <audio
              ref={audioRef}
              src={word.audioUrl}
              onEnded={handleAudioEnded}
              onError={() => setIsPlaying(false)}
            />
          </div>
        )}

        {/* Vietnamese Meaning */}
        <div className="pt-4 border-t border-gray-200">
          <p className="text-sm text-gray-500 mb-1">Nghĩa tiếng Việt</p>
          <p className="text-2xl font-semibold text-gray-900">
            {word.meaningVi}
          </p>
        </div>

        {/* Additional Info */}
        <div className="flex items-center justify-center space-x-4 text-sm text-gray-500 pt-2">
          {word.levelName && (
            <span className="px-3 py-1 bg-blue-100 text-blue-700 rounded-full">
              {word.levelName}
            </span>
          )}
          {word.topicName && (
            <span className="px-3 py-1 bg-purple-100 text-purple-700 rounded-full">
              {word.topicName}
            </span>
          )}
        </div>
      </div>
    </div>
  );
};

export default WordCard;
