import React from 'react';

export default function Spinner({ size = 24 }) {
  return (
    <div
      className="animate-spin rounded-full border-2 border-gray-200 border-t-primary-600"
      style={{ width: size, height: size }}
    />
  );
}
