import { useState, useRef } from 'react';
import { 
  PhotoIcon, 
  XMarkIcon, 
  ArrowUpTrayIcon,
  ExclamationCircleIcon 
} from '@heroicons/react/24/outline';
import api from '../../config/api';

/**
 * ImageUploader - Component for uploading images to questions and detailed answers
 * Requirements: 1.3, 2.3, 10.2
 * Validates:
 *   - Property 3: Liên kết hình ảnh với câu hỏi
 *   - Property 45: Validation file upload
 */
const ImageUploader = ({ 
  imageUrl = '', 
  onChange, 
  disabled = false,
  label = 'Hình ảnh minh họa',
  maxSizeMB = 5,
  acceptedTypes = ['image/jpeg', 'image/png', 'image/gif']
}) => {
  const [isUploading, setIsUploading] = useState(false);
  const [error, setError] = useState('');
  const [dragActive, setDragActive] = useState(false);
  const fileInputRef = useRef(null);

  const acceptedExtensions = acceptedTypes.map(type => {
    const ext = type.split('/')[1];
    return ext === 'jpeg' ? '.jpg, .jpeg' : `.${ext}`;
  }).join(', ');

  const validateFile = (file) => {
    // Check file type
    if (!acceptedTypes.includes(file.type)) {
      return `Chỉ chấp nhận file ${acceptedExtensions}`;
    }

    // Check file size (convert MB to bytes)
    const maxSizeBytes = maxSizeMB * 1024 * 1024;
    if (file.size > maxSizeBytes) {
      return `Kích thước file không được vượt quá ${maxSizeMB}MB`;
    }

    return null;
  };

  const uploadFile = async (file) => {
    const validationError = validateFile(file);
    if (validationError) {
      setError(validationError);
      return;
    }

    setIsUploading(true);
    setError('');

    try {
      const formData = new FormData();
      formData.append('file', file);

      const response = await api.post('/images/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      if (response.data.success && response.data.data?.imageUrl) {
        onChange(response.data.data.imageUrl);
      } else {
        setError(response.data.message || 'Không thể tải lên hình ảnh');
      }
    } catch (err) {
      console.error('Upload error:', err);
      setError(err.response?.data?.message || 'Không thể tải lên hình ảnh. Vui lòng thử lại.');
    } finally {
      setIsUploading(false);
    }
  };

  const handleFileSelect = (e) => {
    const file = e.target.files?.[0];
    if (file) {
      uploadFile(file);
    }
    // Reset input to allow selecting the same file again
    e.target.value = '';
  };

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);

    if (disabled || isUploading) return;

    const file = e.dataTransfer.files?.[0];
    if (file) {
      uploadFile(file);
    }
  };

  const handleRemoveImage = () => {
    onChange('');
    setError('');
  };

  const handleUrlInput = (e) => {
    onChange(e.target.value);
    setError('');
  };

  return (
    <div className="space-y-3">
      <label className="block text-sm font-medium text-gray-700">
        {label}
      </label>

      {/* Current image preview */}
      {imageUrl && (
        <div className="relative inline-block">
          <img
            src={imageUrl}
            alt="Preview"
            className="max-h-48 rounded-lg border border-gray-200 shadow-sm"
            onError={(e) => {
              e.target.style.display = 'none';
              setError(`Không thể tải hình ảnh từ URL này. Vui lòng kiểm tra:\n- URL phải bắt đầu bằng http:// hoặc https://\n- URL phải trỏ trực tiếp đến file ảnh\n- Hoặc upload file từ máy tính`);
            }}
            onLoad={() => {
              // Clear error when image loads successfully
              setError('');
            }}
          />
          {!disabled && (
            <button
              type="button"
              onClick={handleRemoveImage}
              className="absolute -top-2 -right-2 p-1 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors shadow-md"
              title="Xóa hình ảnh"
            >
              <XMarkIcon className="w-4 h-4" />
            </button>
          )}
        </div>
      )}

      {/* Upload area */}
      {!imageUrl && (
        <div
          onDragEnter={handleDrag}
          onDragLeave={handleDrag}
          onDragOver={handleDrag}
          onDrop={handleDrop}
          className={`
            relative border-2 border-dashed rounded-lg p-6 text-center transition-colors
            ${dragActive 
              ? 'border-primary-500 bg-primary-50' 
              : 'border-gray-300 hover:border-gray-400'
            }
            ${disabled || isUploading ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
          `}
          onClick={() => !disabled && !isUploading && fileInputRef.current?.click()}
        >
          <input
            ref={fileInputRef}
            type="file"
            accept={acceptedTypes.join(',')}
            onChange={handleFileSelect}
            disabled={disabled || isUploading}
            className="hidden"
          />

          {isUploading ? (
            <div className="flex flex-col items-center gap-2">
              <svg className="animate-spin h-8 w-8 text-primary-600" viewBox="0 0 24 24">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
              </svg>
              <span className="text-sm text-gray-600">Đang tải lên...</span>
            </div>
          ) : (
            <div className="flex flex-col items-center gap-2">
              <ArrowUpTrayIcon className="w-10 h-10 text-gray-400" />
              <div>
                <span className="text-primary-600 font-medium">Nhấp để chọn file</span>
                <span className="text-gray-500"> hoặc kéo thả vào đây</span>
              </div>
              <p className="text-xs text-gray-400">
                {acceptedExtensions} (tối đa {maxSizeMB}MB)
              </p>
            </div>
          )}
        </div>
      )}

      {/* URL input alternative */}
      <div className="flex items-center gap-2">
        <PhotoIcon className="w-5 h-5 text-gray-400 flex-shrink-0" />
        <input
          type="url"
          value={imageUrl}
          onChange={handleUrlInput}
          placeholder="Hoặc nhập URL hình ảnh..."
          disabled={disabled || isUploading}
          className="flex-1 input-field text-sm"
        />
      </div>

      {/* Error message */}
      {error && (
        <div className="flex items-center gap-2 p-3 bg-red-50 border border-red-200 rounded-lg">
          <ExclamationCircleIcon className="w-5 h-5 text-red-500 flex-shrink-0" />
          <p className="text-sm text-red-600">{error}</p>
        </div>
      )}
    </div>
  );
};

export default ImageUploader;
