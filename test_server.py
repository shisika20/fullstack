#!/usr/bin/env python3
"""
Simple HTTP server to test the Java JSON Server Monitor application.
This server serves JSON data and can be used to simulate a real server.
"""

import http.server
import socketserver
import json
import os
import time
from datetime import datetime

PORT = 8080

class JSONHandler(http.server.SimpleHTTPRequestHandler):
    def do_GET(self):
        if self.path == '/api/data.json':
            self.send_response(200)
            self.send_header('Content-type', 'application/json')
            self.send_header('Access-Control-Allow-Origin', '*')
            self.end_headers()
            
            # Generate dynamic JSON response
            response_data = {
                "id": int(time.time()),
                "name": "Dynamic Server Data",
                "timestamp": datetime.now().isoformat() + "Z",
                "server_info": {
                    "port": PORT,
                    "uptime_seconds": int(time.time() - start_time),
                    "requests_served": getattr(self.server, 'request_count', 0)
                },
                "random_data": {
                    "temperature": round(20 + (time.time() % 10), 2),
                    "cpu_usage": round((time.time() % 100), 1),
                    "memory_usage": round(50 + (time.time() % 30), 1)
                },
                "status": "running"
            }
            
            # Increment request counter
            if not hasattr(self.server, 'request_count'):
                self.server.request_count = 0
            self.server.request_count += 1
            
            self.wfile.write(json.dumps(response_data, indent=2).encode())
            
        elif self.path == '/':
            self.send_response(200)
            self.send_header('Content-type', 'text/html')
            self.end_headers()
            
            html_response = f"""
            <!DOCTYPE html>
            <html>
            <head>
                <title>JSON Test Server</title>
                <style>
                    body {{ font-family: Arial, sans-serif; margin: 40px; }}
                    .endpoint {{ background: #f5f5f5; padding: 10px; margin: 10px 0; }}
                    .json {{ background: #f0f0f0; padding: 15px; white-space: pre; font-family: monospace; }}
                </style>
            </head>
            <body>
                <h1>JSON Test Server</h1>
                <p>Server running on port {PORT}</p>
                <p>Started at: {datetime.fromtimestamp(start_time).strftime('%Y-%m-%d %H:%M:%S')}</p>
                
                <h2>Available Endpoints:</h2>
                <div class="endpoint">
                    <strong>GET /api/data.json</strong> - Returns dynamic JSON data
                    <br><a href="/api/data.json">Click here to test</a>
                </div>
                
                <h2>Usage with Java Application:</h2>
                <p>Run your Java application with:</p>
                <code>java -jar json-server-monitor.jar http://localhost:{PORT}/api/data.json</code>
                
                <h2>Sample Response:</h2>
                <div class="json">{{
  "id": 1234567890,
  "name": "Dynamic Server Data",
  "timestamp": "2024-01-15T10:30:00Z",
  "server_info": {{
    "port": {PORT},
    "uptime_seconds": 123,
    "requests_served": 5
  }},
  "random_data": {{
    "temperature": 23.45,
    "cpu_usage": 67.8,
    "memory_usage": 78.9
  }},
  "status": "running"
}}</div>
            </body>
            </html>
            """
            self.wfile.write(html_response.encode())
        else:
            self.send_response(404)
            self.end_headers()
            self.wfile.write(b'Not Found')

def main():
    global start_time
    start_time = time.time()
    
    with socketserver.TCPServer(("", PORT), JSONHandler) as httpd:
        print(f"JSON Test Server starting on port {PORT}")
        print(f"Access the server at: http://localhost:{PORT}")
        print(f"JSON endpoint: http://localhost:{PORT}/api/data.json")
        print("Press Ctrl+C to stop the server")
        
        try:
            httpd.serve_forever()
        except KeyboardInterrupt:
            print("\nShutting down server...")
            httpd.shutdown()

if __name__ == "__main__":
    main()