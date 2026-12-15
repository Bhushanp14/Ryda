# Django Channels WebSocket Architecture

## 1. Component Hierarchy
Real-time WebSockets are powered by **Django Channels 4.0** with **Redis** as the Channel Layer in-memory broker.

```
[ Android Client ] 
       | (WSS Request)
       v
[ Nginx Reverse Proxy ] 
       | (Upgrade: websocket)
       v
[ Daphne (ASGI Server) ] 
       | (Routes to Consumer)
       v
[ ClubRideConsumer ] <---> [ Redis Channel Layer ] <---> [ Other Participants ]
```

---

## 2. Channel Groups & Consumer Logic (`ClubRideConsumer`)
- **Group Naming Convention:** `club_ride_{session_id}`
- **Connect Lifecycle:**
  1. Consumer parses `session_id` from URL path and `token` from query parameter or `Authorization` header.
  2. Validates user is an approved participant in target `CLUB_RIDE_SESSION`.
  3. If authorized, accepts connection (`self.accept()`) and adds channel to Redis group:
     `async_to_sync(self.channel_layer.group_add)(self.room_group_name, self.channel_name)`
  4. Rejects connection with HTTP 403 / WS 4001 if token is missing or unauthorized.

---

## 3. Message Routing & Broadcasting
When a client sends a `location_update` payload over WS:
1. Consumer receives JSON in `receive_json(self, content)`.
2. Validates lat/lng bounds and speed sanity.
3. Broadcasts payload to Redis group:
   ```python
   async_to_sync(self.channel_layer.group_send)(
       self.room_group_name,
       {
           "type": "location_broadcast",
           "user_id": self.user.id,
           "username": self.user.username,
           "lat": content["lat"],
           "lng": content["lng"],
           "speed_kmh": content["speed_kmh"],
           "heading": content["heading"],
       }
   )
   ```
4. Each connected client's consumer receives `location_broadcast` event and pushes JSON down its open socket.
