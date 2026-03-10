import asyncio
import websockets
import json
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger('XTS-WebSocket-Client')

async def connect_and_listen():
    uri = "ws://localhost:8080/api/ws/open-positions-data"
    logger.info(f"Connecting to unified backend at {uri}")
    try:
        async with websockets.connect(uri) as websocket:
            logger.info("Connection established successfully!")
            
            # Send initial auth payload matching what socketInstance sends
            auth_payload = {
                "token": "TEST_TOKEN",
                "otpSessionId": "TEST_OTP_SESSION",
                "mobileNumber": "1234567890",
                "clientId": "TEST_CLIENT",
                "userId": "TEST_USER"
            }
            logger.info(f"Authenticating with: {auth_payload}")
            await websocket.send(json.dumps(auth_payload))
            
            logger.info("Awaiting OrderStatusFeed updates...")
            while True:
                message = await websocket.recv()
                logger.info(f"Received Server Message:\n{message}")
                
    except Exception as e:
        logger.error(f"WebSocket connection failed: {str(e)}")

if __name__ == "__main__":
    asyncio.get_event_loop().run_until_complete(connect_and_listen())
