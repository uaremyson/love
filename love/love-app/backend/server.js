const express = require('express');
const http = require('http');
const socketIO = require('socket.io');
const mongoose = require('mongoose');
const cors = require('cors');

const app = express();
const server = http.createServer(app);
const io = socketIO(server, {
  cors: {
    origin: '*',
    methods: ['GET', 'POST']
  }
});

// 连接MongoDB
mongoose.connect('mongodb://localhost:27017/love-app', {
  useNewUrlParser: true,
  useUnifiedTopology: true
}).then(() => {
  console.log('Connected to MongoDB');
}).catch(err => {
  console.error('Error connecting to MongoDB:', err);
});

// 定义模型
const User = mongoose.model('User', {
  id: String,
  name: String,
  partner_id: String,
  locked_apps: [String]
});

const AppUsageData = mongoose.model('AppUsageData', {
  user_id: String,
  date: Date,
  app_package: String,
  duration_ms: Number
});

const Message = mongoose.model('Message', {
  id: String,
  sender_id: String,
  receiver_id: String,
  content: String,
  type: String,
  timestamp: Date
});

// 硬编码的情侣配对码
const COUPLE_CODES = {
  '123456': 'couple1',
  '654321': 'couple2'
};

// 存储用户连接
const userConnections = new Map();

io.on('connection', (socket) => {
  console.log('New client connected:', socket.id);
  
  // 绑定情侣关系
  socket.on('bind', (data) => {
    const { name, code } = data;
    const coupleId = COUPLE_CODES[code];
    
    if (coupleId) {
      // 查找或创建用户
      User.findOne({ id: socket.id }).then(existingUser => {
        if (existingUser) {
          existingUser.name = name;
          existingUser.save();
        } else {
          const newUser = new User({
            id: socket.id,
            name: name,
            partner_id: '',
            locked_apps: []
          });
          newUser.save();
        }
        
        // 查找情侣中的另一个用户
        User.findOne({ partner_id: socket.id }).then(partner => {
          if (partner) {
            // 已经有配对
            socket.emit('bind_success', { partner: partner.name });
            // 通知对方
            if (userConnections.has(partner.id)) {
              userConnections.get(partner.id).emit('bind_success', { partner: name });
            }
          } else {
            // 查找同一个情侣码的其他用户
            User.findOne({ id: { $ne: socket.id } }).then(otherUser => {
              if (otherUser) {
                // 配对成功
                User.updateOne({ id: socket.id }, { partner_id: otherUser.id }).exec();
                User.updateOne({ id: otherUser.id }, { partner_id: socket.id }).exec();
                
                socket.emit('bind_success', { partner: otherUser.name });
                // 通知对方
                if (userConnections.has(otherUser.id)) {
                  userConnections.get(otherUser.id).emit('bind_success', { partner: name });
                }
              } else {
                // 等待对方
                socket.emit('bind_pending', { message: '等待对方连接...' });
              }
            });
          }
        });
      });
      
      userConnections.set(socket.id, socket);
    } else {
      socket.emit('bind_error', { message: '无效的配对码' });
    }
  });
  
  // 处理应用锁定
  socket.on('lock_app', (data) => {
    const { partner_id, app_package } = data;
    
    // 更新数据库
    User.updateOne({ id: partner_id }, { $addToSet: { locked_apps: app_package } }).exec();
    
    // 通知对方
    if (userConnections.has(partner_id)) {
      userConnections.get(partner_id).emit('lock_app', { app_package });
    }
  });
  
  // 处理应用解锁
  socket.on('unlock_app', (data) => {
    const { partner_id, app_package } = data;
    
    // 更新数据库
    User.updateOne({ id: partner_id }, { $pull: { locked_apps: app_package } }).exec();
    
    // 通知对方
    if (userConnections.has(partner_id)) {
      userConnections.get(partner_id).emit('unlock_app', { app_package });
    }
  });
  
  // 处理消息
  socket.on('send_message', (data) => {
    const { receiver_id, content, type } = data;
    
    const newMessage = new Message({
      id: Date.now().toString(),
      sender_id: socket.id,
      receiver_id: receiver_id,
      content: content,
      type: type || 'text',
      timestamp: new Date()
    });
    
    newMessage.save();
    
    // 通知接收方
    if (userConnections.has(receiver_id)) {
      userConnections.get(receiver_id).emit('new_message', newMessage);
    }
  });
  
  // 断开连接
  socket.on('disconnect', () => {
    console.log('Client disconnected:', socket.id);
    userConnections.delete(socket.id);
  });
});

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
