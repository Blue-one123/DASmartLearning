# Common Components

This directory contains reusable UI components used throughout the application.

## Components

### LoadingSpinner

A reusable loading spinner component for indicating loading states.

**Props:**
- `size` (string): Size of the spinner - 'sm', 'md', 'lg', 'xl'. Default: 'md'
- `text` (string): Optional text to display below the spinner
- `fullScreen` (boolean): Whether to display as a full-screen overlay. Default: false
- `className` (string): Additional CSS classes

**Usage:**
```jsx
import { LoadingSpinner } from '../components/Common';

// Basic usage
<LoadingSpinner />

// With text
<LoadingSpinner text="Đang tải dữ liệu..." />

// Full screen
<LoadingSpinner fullScreen text="Đang xử lý..." />

// Custom size
<LoadingSpinner size="lg" />
```

---

### EmptyState

A reusable empty state component for displaying when there's no data.

**Props:**
- `icon` (Component): Custom icon component to display
- `iconType` (string): Predefined icon type - 'default', 'folder', 'document', 'users', 'chart', 'question'
- `title` (string): Title text
- `description` (string): Description text
- `action` (function): Primary action callback
- `actionText` (string): Primary action button text
- `secondaryAction` (function): Secondary action callback
- `secondaryActionText` (string): Secondary action button text
- `className` (string): Additional CSS classes

**Usage:**
```jsx
import { EmptyState } from '../components/Common';

// Basic usage
<EmptyState
  iconType="document"
  title="Không có câu hỏi"
  description="Bắt đầu bằng cách tạo câu hỏi đầu tiên"
/>

// With action
<EmptyState
  iconType="folder"
  title="Chưa có dữ liệu"
  description="Nhấn nút bên dưới để bắt đầu"
  action={handleCreate}
  actionText="Tạo mới"
/>

// With custom icon
import { DocumentIcon } from '@heroicons/react/24/outline';

<EmptyState
  icon={DocumentIcon}
  title="Custom icon"
  description="Using a custom icon"
/>
```

---

### ErrorAlert

A reusable alert component for displaying errors, warnings, info, and success messages.

**Props:**
- `type` (string): Alert type - 'error', 'warning', 'info', 'success'. Default: 'error'
- `title` (string): Alert title
- `message` (string): Alert message
- `onClose` (function): Close callback
- `onRetry` (function): Retry action callback
- `retryText` (string): Retry button text. Default: 'Thử lại'
- `dismissible` (boolean): Whether the alert can be dismissed. Default: true
- `className` (string): Additional CSS classes

**Usage:**
```jsx
import { ErrorAlert } from '../components/Common';

// Error alert
<ErrorAlert
  type="error"
  title="Lỗi tải dữ liệu"
  message="Không thể kết nối đến máy chủ"
  onClose={() => setError(null)}
  onRetry={loadData}
/>

// Warning alert
<ErrorAlert
  type="warning"
  title="Cảnh báo"
  message="Dữ liệu có thể không chính xác"
/>

// Success alert
<ErrorAlert
  type="success"
  title="Thành công"
  message="Đã lưu thay đổi"
  onClose={() => setSuccess(null)}
/>

// Info alert
<ErrorAlert
  type="info"
  title="Thông tin"
  message="Hệ thống sẽ bảo trì vào 2h sáng"
  dismissible={false}
/>
```

---

### SkeletonLoader

A skeleton loader component for displaying loading placeholders.

**Props:**
- `type` (string): Type of skeleton - 'card', 'question-card', 'classroom-card', 'student-card', 'leaderboard-item', 'stats-card', 'table-row', 'chart', 'text', 'title'
- `count` (number): Number of skeleton items to display. Default: 1

**Usage:**
```jsx
import { SkeletonLoader } from '../components/Common';

// Single skeleton
<SkeletonLoader type="card" />

// Multiple skeletons
<SkeletonLoader type="question-card" count={5} />

// Different types
<SkeletonLoader type="stats-card" count={4} />
<SkeletonLoader type="table-row" count={10} />
<SkeletonLoader type="chart" />
```

---

### Breadcrumb

A breadcrumb navigation component.

**Props:**
- `items` (array): Array of breadcrumb items with `label` and optional `href`

**Usage:**
```jsx
import { Breadcrumb } from '../components/Common';

const breadcrumbItems = [
  { label: 'Trang chủ', href: '/teacher' },
  { label: 'Ngân hàng câu hỏi' }
];

<Breadcrumb items={breadcrumbItems} />
```

---

### ConfirmDialog

A confirmation dialog component.

**Props:**
- `isOpen` (boolean): Whether the dialog is open
- `onClose` (function): Close callback
- `onConfirm` (function): Confirm callback
- `title` (string): Dialog title
- `message` (string): Dialog message
- `confirmText` (string): Confirm button text
- `cancelText` (string): Cancel button text
- `variant` (string): Dialog variant - 'danger', 'warning', 'info'

**Usage:**
```jsx
import { ConfirmDialog } from '../components/Common';

<ConfirmDialog
  isOpen={showDialog}
  onClose={() => setShowDialog(false)}
  onConfirm={handleDelete}
  title="Xóa câu hỏi"
  message="Bạn có chắc chắn muốn xóa câu hỏi này?"
  confirmText="Xóa"
  cancelText="Hủy"
  variant="danger"
/>
```

---

## Toast Notifications

The application uses `react-hot-toast` for toast notifications. Toast notifications are configured globally in `App.js`.

**Usage:**
```jsx
import toast from 'react-hot-toast';

// Success toast
toast.success('Đã lưu thành công!');

// Error toast
toast.error('Không thể lưu dữ liệu');

// Warning toast (custom)
toast('Cảnh báo: Dữ liệu có thể không chính xác', {
  icon: '⚠️',
});

// Loading toast
const loadingToast = toast.loading('Đang xử lý...');
// Later, update it
toast.success('Hoàn thành!', { id: loadingToast });
// Or dismiss it
toast.dismiss(loadingToast);

// Promise-based toast
toast.promise(
  saveData(),
  {
    loading: 'Đang lưu...',
    success: 'Đã lưu thành công!',
    error: 'Không thể lưu dữ liệu',
  }
);
```

---

## Best Practices

### Loading States

1. **Always show loading indicators** for async operations
2. **Use skeleton loaders** for content that's loading
3. **Use loading spinners** for actions and buttons
4. **Disable interactive elements** during loading

```jsx
// Good
{loading ? (
  <SkeletonLoader type="card" count={5} />
) : (
  <DataList data={data} />
)}

// Bad - no loading indicator
<DataList data={data} />
```

### Error Handling

1. **Always catch and display errors** from async operations
2. **Provide retry actions** when appropriate
3. **Use user-friendly error messages**
4. **Log errors** to console for debugging

```jsx
// Good
try {
  await saveData();
  toast.success('Đã lưu thành công!');
} catch (error) {
  console.error('Save error:', error);
  toast.error(error.userMessage || 'Không thể lưu dữ liệu');
}

// Bad - no error handling
await saveData();
toast.success('Đã lưu thành công!');
```

### Empty States

1. **Always show empty states** when there's no data
2. **Provide helpful guidance** on what to do next
3. **Include actions** to help users get started

```jsx
// Good
{data.length === 0 ? (
  <EmptyState
    title="Chưa có dữ liệu"
    description="Bắt đầu bằng cách tạo mục đầu tiên"
    action={handleCreate}
    actionText="Tạo mới"
  />
) : (
  <DataList data={data} />
)}

// Bad - just showing nothing
{data.length > 0 && <DataList data={data} />}
```

### Toast Notifications

1. **Use appropriate toast types** (success, error, warning, info)
2. **Keep messages concise** and actionable
3. **Update loading toasts** instead of creating new ones
4. **Set appropriate durations** (success: 3s, error: 5s)

```jsx
// Good - update loading toast
const loadingToast = toast.loading('Đang xử lý...');
try {
  await processData();
  toast.success('Hoàn thành!', { id: loadingToast });
} catch (error) {
  toast.error('Lỗi xử lý', { id: loadingToast });
}

// Bad - multiple toasts
toast.loading('Đang xử lý...');
try {
  await processData();
  toast.success('Hoàn thành!');
} catch (error) {
  toast.error('Lỗi xử lý');
}
```
