import { useState, useRef } from 'react';
import { QRCodeSVG } from 'qrcode.react';
import {
  XMarkIcon,
  ClipboardDocumentCheckIcon,
  ArrowDownTrayIcon,
  PrinterIcon,
  EnvelopeIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';

const ShareCodeModal = ({ classroom, onClose }) => {
  const [copied, setCopied] = useState(false);
  const qrCodeRef = useRef(null);

  if (!classroom) return null;

  const handleCopyCode = async () => {
    try {
      await navigator.clipboard.writeText(classroom.classCode);
      setCopied(true);
      toast.success('Đã sao chép mã lớp!');
      setTimeout(() => setCopied(false), 2000);
    } catch (error) {
      console.error('Error copying to clipboard:', error);
      toast.error('Không thể sao chép mã lớp');
    }
  };

  const handleDownloadQR = () => {
    try {
      const svg = qrCodeRef.current.querySelector('svg');
      const svgData = new XMLSerializer().serializeToString(svg);
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      const img = new Image();
      
      img.onload = () => {
        canvas.width = img.width;
        canvas.height = img.height;
        ctx.drawImage(img, 0, 0);
        
        const pngFile = canvas.toDataURL('image/png');
        const downloadLink = document.createElement('a');
        downloadLink.download = `QR-${classroom.classCode}.png`;
        downloadLink.href = pngFile;
        downloadLink.click();
        
        toast.success('Đã tải xuống mã QR!');
      };
      
      img.src = 'data:image/svg+xml;base64,' + btoa(encodeURIComponent(svgData));
    } catch (error) {
      console.error('Error downloading QR code:', error);
      toast.error('Không thể tải xuống mã QR');
    }
  };

  const handleShareViaEmail = () => {
    const subject = encodeURIComponent(`Mời tham gia lớp ${classroom.name}`);
    const body = encodeURIComponent(
      `Xin chào,\n\n` +
      `Bạn được mời tham gia lớp học "${classroom.name}" (Khối ${classroom.grade}).\n\n` +
      `Thông tin lớp học:\n` +
      `- Tên lớp: ${classroom.name}\n` +
      `- Khối: ${classroom.grade}\n` +
      `- Năm học: ${classroom.schoolYear}\n` +
      `- Mã lớp: ${classroom.classCode}\n\n` +
      `Vui lòng sử dụng mã này để tham gia lớp học trên hệ thống Smart Learning.\n\n` +
      `Trân trọng,\n` +
      `${classroom.teacherName || 'Giáo viên'}`
    );
    window.location.href = `mailto:?subject=${subject}&body=${body}`;
  };

  const handlePrint = () => {
    const printWindow = window.open('', '_blank');
    const qrCodeSvg = qrCodeRef.current.querySelector('svg').outerHTML;
    
    const htmlContent = `
      <!DOCTYPE html>
      <html>
        <head>
          <title>Mã lớp ${classroom.classCode}</title>
          <style>
            body {
              font-family: Arial, sans-serif;
              display: flex;
              flex-direction: column;
              align-items: center;
              justify-content: center;
              min-height: 100vh;
              margin: 0;
              padding: 20px;
            }
            .container {
              text-align: center;
              max-width: 600px;
            }
            h1 {
              color: #1f2937;
              margin-bottom: 10px;
            }
            .class-info {
              background: #f3f4f6;
              padding: 20px;
              border-radius: 10px;
              margin: 20px 0;
            }
            .class-code {
              font-size: 48px;
              font-weight: bold;
              color: #3b82f6;
              font-family: monospace;
              letter-spacing: 4px;
              margin: 20px 0;
              padding: 20px;
              background: white;
              border: 3px dashed #3b82f6;
              border-radius: 10px;
            }
            .qr-code {
              margin: 30px 0;
              display: flex;
              justify-content: center;
            }
            .info-row {
              display: flex;
              justify-content: space-between;
              padding: 10px 0;
              border-bottom: 1px solid #e5e7eb;
            }
            .info-row:last-child {
              border-bottom: none;
            }
            .label {
              font-weight: bold;
              color: #6b7280;
            }
            .value {
              color: #1f2937;
            }
            .instructions {
              background: #dbeafe;
              padding: 15px;
              border-radius: 8px;
              margin-top: 20px;
              text-align: left;
            }
            .instructions h3 {
              margin-top: 0;
              color: #1e40af;
            }
            @media print {
              body {
                padding: 0;
              }
            }
          </style>
        </head>
        <body>
          <div class="container">
            <h1>Mã Lớp Học</h1>
            <div class="class-info">
              <div class="info-row">
                <span class="label">Tên lớp:</span>
                <span class="value">${classroom.name}</span>
              </div>
              <div class="info-row">
                <span class="label">Khối:</span>
                <span class="value">${classroom.grade}</span>
              </div>
              <div class="info-row">
                <span class="label">Năm học:</span>
                <span class="value">${classroom.schoolYear}</span>
              </div>
            </div>
            
            <div class="class-code">${classroom.classCode}</div>
            
            <div class="qr-code">
              ${qrCodeSvg}
            </div>
            
            <div class="instructions">
              <h3>Hướng dẫn tham gia:</h3>
              <ol style="margin: 10px 0; padding-left: 20px;">
                <li>Đăng nhập vào hệ thống Smart Learning</li>
                <li>Chọn "Tham gia lớp học"</li>
                <li>Nhập mã lớp hoặc quét mã QR</li>
                <li>Xác nhận tham gia</li>
              </ol>
            </div>
          </div>
        </body>
      </html>
    `;
    
    printWindow.document.open();
    printWindow.document.write(htmlContent);
    printWindow.document.close();
    printWindow.focus();
    
    setTimeout(() => {
      printWindow.print();
    }, 250);
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl max-w-lg w-full max-h-[90vh] overflow-y-auto">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <h2 className="text-2xl font-bold text-gray-900">Chia sẻ mã lớp</h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
            aria-label="Đóng"
          >
            <XMarkIcon className="w-6 h-6 text-gray-500" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6 space-y-6">
          {/* Classroom Info */}
          <div className="bg-gradient-to-br from-primary-50 to-blue-50 rounded-lg p-4">
            <h3 className="text-lg font-semibold text-gray-900 mb-2">{classroom.name}</h3>
            <div className="text-sm text-gray-600 space-y-1">
              <p>Khối {classroom.grade} • Năm học {classroom.schoolYear}</p>
              <p>{classroom.studentCount || 0} học sinh</p>
            </div>
          </div>

          {/* Class Code Display */}
          <div className="text-center py-6 bg-primary-50 rounded-lg border-2 border-dashed border-primary-300">
            <p className="text-sm text-gray-600 mb-2 font-medium">Mã lớp học</p>
            <p className="text-5xl font-bold font-mono text-primary-600 tracking-wider">
              {classroom.classCode}
            </p>
          </div>

          {/* Copy Button */}
          <button
            onClick={handleCopyCode}
            className={`w-full flex items-center justify-center space-x-2 px-4 py-3 rounded-lg transition-all ${
              copied
                ? 'bg-green-600 text-white'
                : 'bg-primary-600 text-white hover:bg-primary-700'
            }`}
          >
            <ClipboardDocumentCheckIcon className="w-5 h-5" />
            <span className="font-medium">
              {copied ? 'Đã sao chép!' : 'Sao chép mã lớp'}
            </span>
          </button>

          {/* QR Code Section */}
          <div className="space-y-3">
            <h3 className="text-lg font-semibold text-gray-900 text-center">Mã QR</h3>
            <div className="flex justify-center p-6 bg-white border-2 border-gray-200 rounded-lg">
              <div ref={qrCodeRef}>
                <QRCodeSVG
                  value={classroom.classCode}
                  size={200}
                  level="H"
                  marginSize={4}
                />
              </div>
            </div>
            <p className="text-sm text-gray-600 text-center">
              Học sinh có thể quét mã QR để tham gia lớp
            </p>
            
            {/* Download QR Button */}
            <button
              onClick={handleDownloadQR}
              className="w-full flex items-center justify-center space-x-2 px-4 py-2 bg-green-100 text-green-700 rounded-lg hover:bg-green-200 transition-colors"
            >
              <ArrowDownTrayIcon className="w-5 h-5" />
              <span className="font-medium">Tải xuống mã QR</span>
            </button>
          </div>

          {/* Sharing Options */}
          <div className="space-y-2">
            <h3 className="text-sm font-semibold text-gray-700 mb-3">Tùy chọn chia sẻ</h3>
            
            <button
              onClick={handleShareViaEmail}
              className="w-full flex items-center justify-center space-x-2 px-4 py-3 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition-colors"
            >
              <EnvelopeIcon className="w-5 h-5" />
              <span className="font-medium">Chia sẻ qua Email</span>
            </button>

            <button
              onClick={handlePrint}
              className="w-full flex items-center justify-center space-x-2 px-4 py-3 bg-purple-100 text-purple-700 rounded-lg hover:bg-purple-200 transition-colors"
            >
              <PrinterIcon className="w-5 h-5" />
              <span className="font-medium">In mã lớp</span>
            </button>
          </div>

          {/* Instructions */}
          <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
            <h4 className="font-semibold text-blue-900 mb-2">💡 Hướng dẫn</h4>
            <ul className="text-sm text-blue-800 space-y-1">
              <li>• Học sinh sử dụng mã này để tham gia lớp học</li>
              <li>• Mã lớp có thể được chia sẻ qua email, tin nhắn hoặc viết lên bảng</li>
              <li>• Mã QR giúp học sinh tham gia nhanh chóng bằng camera</li>
              <li>• Bạn có thể in mã lớp để dán trong lớp học</li>
            </ul>
          </div>
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-gray-200">
          <button
            onClick={onClose}
            className="w-full btn-secondary"
          >
            Đóng
          </button>
        </div>
      </div>
    </div>
  );
};

export default ShareCodeModal;
