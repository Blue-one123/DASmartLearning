/**
 * HTML Utility Functions
 * Provides helper functions for handling HTML content
 */

/**
 * Decode HTML entities in text
 * Converts HTML entities like &#43; back to their original characters
 * @param {string} text - Text containing HTML entities
 * @returns {string} Decoded text
 */
export const decodeHtmlEntities = (text) => {
  if (!text) return text;
  const textarea = document.createElement('textarea');
  textarea.innerHTML = text;
  return textarea.value;
};

/**
 * Truncate text content with HTML entity decoding
 * @param {string} content - Content to truncate
 * @param {number} maxLength - Maximum length (default 150)
 * @returns {string} Truncated and decoded text
 */
export const truncateContent = (content, maxLength = 150) => {
  if (!content) return '';
  const decoded = decodeHtmlEntities(content);
  if (decoded.length <= maxLength) return decoded;
  return decoded.substring(0, maxLength) + '...';
};

export default {
  decodeHtmlEntities,
  truncateContent
};
