// File này nằm trong package entity.
package com.luxurywatches.backend.entity;

// "enum" là một kiểu dữ liệu đặc biệt trong Java, dùng để định nghĩa một tập hợp các hằng số cố định.
// Việc sử dụng enum cho Role (vai trò) tốt hơn nhiều so với dùng String thông thường vì:
// 1. An toàn kiểu dữ liệu: Bạn không thể gán một giá trị vai trò không hợp lệ (ví dụ: "GUESS" hay "admon").
// 2. Dễ đọc và bảo trì: Code rõ ràng hơn, biết chính xác các vai trò có thể có trong hệ thống.
public enum Role {
    // Định nghĩa vai trò cho người dùng thông thường.
    USER,
    // Định nghĩa vai trò cho quản trị viên, người có quyền cao hơn.
    ADMIN
}