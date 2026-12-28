const WebSocket = require('ws');
const express = require('express');
const http = require('http');

const app = express();
const server = http.createServer(app);
const wss = new WebSocket.Server({ server });

// Store connected clients
const clients = new Map();
const activeCalls = new Map();

wss.on('connection', (ws) => {
  console.log('New client connected');
  
  const clientId = generateId();
  clients.set(clientId, ws);
  
  ws.on('message', (data) => {
    try {
      const message = JSON.parse(data);
      handleMessage(clientId, message, ws);
    } catch (error) {
      console.error('Error parsing message:', error);
    }
  });
  
  ws.on('close', () => {
    console.log('Client disconnected:', clientId);
    clients.delete(clientId);
    
    // End any active calls
    for (const [callId, call] of activeCalls.entries()) {
      if (call.caller === clientId || call.callee === clientId) {
        endCall(callId);
      }
    }
  });
  
  ws.on('error', (error) => {
    console.error('WebSocket error:', error);
  });
  
  // Send client their ID
  ws.send(JSON.stringify({
    type: 'connected',
    clientId: clientId
  }));
});

function handleMessage(clientId, message, ws) {
  console.log('Received message:', message.type, 'from', clientId);
  
  switch (message.type) {
    case 'register':
      // Register client with phone number
      clients.set(message.phoneNumber, ws);
      clients.get(clientId).phoneNumber = message.phoneNumber;
      break;
      
    case 'call':
      // Initiate a call
      const callId = generateId();
      const calleeWs = findClientByNumber(message.to);
      
      if (calleeWs) {
        activeCalls.set(callId, {
          caller: clientId,
          callee: message.to,
          callId: callId
        });
        
        calleeWs.send(JSON.stringify({
          type: 'incoming_call',
          from: message.from || clientId,
          callId: callId
        }));
        
        ws.send(JSON.stringify({
          type: 'call_initiated',
          callId: callId
        }));
      } else {
        ws.send(JSON.stringify({
          type: 'call_failed',
          reason: 'User not found'
        }));
      }
      break;
      
    case 'accept':
      // Accept incoming call
      const call = activeCalls.get(message.callId);
      if (call) {
        const callerWs = clients.get(call.caller);
        if (callerWs) {
          callerWs.send(JSON.stringify({
            type: 'call_accepted',
            callId: message.callId
          }));
        }
        
        ws.send(JSON.stringify({
          type: 'call_accepted',
          callId: message.callId
        }));
      }
      break;
      
    case 'hangup':
      // End call
      endCall(message.callId);
      break;
      
    case 'video_frame':
      // Forward video frame
      const activeCall = findCallByParticipant(clientId);
      if (activeCall) {
        const otherParty = activeCall.caller === clientId ? activeCall.callee : activeCall.caller;
        const otherWs = clients.get(otherParty) || findClientByNumber(otherParty);
        
        if (otherWs) {
          otherWs.send(JSON.stringify({
            type: 'video_frame',
            data: message.data,
            from: clientId
          }));
        }
      }
      break;
      
    case 'ice_candidate':
    case 'offer':
    case 'answer':
      // Forward WebRTC signaling
      const rtcCall = findCallByParticipant(clientId);
      if (rtcCall) {
        const target = rtcCall.caller === clientId ? rtcCall.callee : rtcCall.caller;
        const targetWs = clients.get(target) || findClientByNumber(target);
        
        if (targetWs) {
          targetWs.send(JSON.stringify(message));
        }
      }
      break;
  }
}

function findClientByNumber(phoneNumber) {
  for (const [id, ws] of clients.entries()) {
    if (ws.phoneNumber === phoneNumber) {
      return ws;
    }
  }
  return clients.get(phoneNumber);
}

function findCallByParticipant(clientId) {
  for (const call of activeCalls.values()) {
    if (call.caller === clientId || call.callee === clientId) {
      return call;
    }
  }
  return null;
}

function endCall(callId) {
  const call = activeCalls.get(callId);
  if (call) {
    const callerWs = clients.get(call.caller);
    const calleeWs = clients.get(call.callee) || findClientByNumber(call.callee);
    
    const endMessage = JSON.stringify({
      type: 'call_ended',
      callId: callId
    });
    
    if (callerWs) callerWs.send(endMessage);
    if (calleeWs) calleeWs.send(endMessage);
    
    activeCalls.delete(callId);
  }
}

function generateId() {
  return Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15);
}

const PORT = process.env.PORT || 8080;
const HOST = process.env.HOST || '0.0.0.0';
server.listen(PORT, HOST, () => {
  console.log(`Facetime signaling server running on ${HOST}:${PORT}`);
  console.log(`WebSocket URL: ${process.env.RAILWAY_PUBLIC_DOMAIN ? 'wss://' + process.env.RAILWAY_PUBLIC_DOMAIN : 'ws://localhost:' + PORT}`);
});
