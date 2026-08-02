import { useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/api/ws';

/**
 * Opens a STOMP connection authenticated with the current access token and
 * subscribes to the caller's private message/notification queues.
 *
 * onMessage(payload) fires for /user/queue/messages
 * onNotification(payload) fires for /user/queue/notifications
 */
export function useWebSocket({ onMessage, onNotification } = {}) {
  const clientRef = useRef(null);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem('accessToken');
    if (!token) return undefined;

    const stompClient = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 4000,
      onConnect: () => {
        setConnected(true);
        if (onMessage) {
          stompClient.subscribe('/user/queue/messages', (frame) => {
            onMessage(JSON.parse(frame.body));
          });
        }
        if (onNotification) {
          stompClient.subscribe('/user/queue/notifications', (frame) => {
            onNotification(JSON.parse(frame.body));
          });
        }
      },
      onDisconnect: () => setConnected(false),
    });

    stompClient.activate();
    clientRef.current = stompClient;

    return () => {
      stompClient.deactivate();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const sendChatMessage = (payload) => {
    clientRef.current?.publish({
      destination: '/app/chat.send',
      body: JSON.stringify(payload),
    });
  };

  return { connected, sendChatMessage };
}
