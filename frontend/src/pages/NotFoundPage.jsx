// src/pages/NotFoundPage.jsximport React from 'react';
import { Link } from 'react-router-dom'; // Import Link để điều hướng về trang chủ

const NotFoundPage = () => {
    return (
        <div className="flex flex-col items-center justify-center h-screen bg-gray-900 text-white">
            <h1 className="text-6xl font-bold text-amber-400">404</h1>
            <h2 className="text-2xl font-semibold mt-4 mb-2">Page Not Found</h2>
            <p className="text-gray-400 mb-6">
                Xin lỗi, trang bạn đang tìm kiếm không tồn tại.
            </p>
            <Link
                to="/"
                className="px-6 py-3 bg-amber-500 text-black font-bold rounded-lg hover:bg-amber-600 transition-colors"
            >
                Quay về Trang Chủ
            </Link>
        </div>
    );
};

export default NotFoundPage;