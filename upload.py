
from http.server import HTTPServer, BaseHTTPRequestHandler
from urllib.parse import unquote
import zipfile
import os
import io
import subprocess

WORKSPACE = os.getcwd()
MAX_SIZE = 100 * 1024 * 1024

class UploadHandler(BaseHTTPRequestHandler):

    def do_GET(self):
        html = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <title>Codespace ZIP Upload</title>
        </head>
        <body style="font-family:Arial;padding:30px">
          <h2>GitHub Codespace ZIP Upload</h2>
          <input type="file" id="file" accept=".zip">
          <br><br>
          <button onclick="upload()">Upload and Extract</button>
          <p id="status"></p>
          <script>
          async function upload() {
            const file = document.getElementById('file').files[0];
            if (!file) return alert('Select a ZIP file');

            const status = document.getElementById('status');
            status.innerText = 'Uploading...';

            const response = await fetch('/upload', {
              method: 'POST',
              headers: {
                'X-Filename': encodeURIComponent(file.name)
              },
              body: file
            });

            status.innerText = await response.text();
          }
          </script>
        </body>
        </html>
        """
        self.send_response(200)
        self.send_header("Content-Type", "text/html")
        self.end_headers()
        self.wfile.write(html.encode())

    def do_POST(self):
        if self.path != "/upload":
            self.send_error(404)
            return

        filename = unquote(
            self.headers.get("X-Filename", "upload.zip")
        )

        if not filename.lower().endswith(".zip"):
            self.send_error(400, "ZIP files only")
            return

        size = int(self.headers.get("Content-Length", 0))

        if size <= 0 or size > MAX_SIZE:
            self.send_error(400, "Invalid file size")
            return

        data = self.rfile.read(size)

        try:
            with zipfile.ZipFile(io.BytesIO(data)) as archive:

                # Reject unsafe paths and suspicious ZIP entries
                for item in archive.infolist():
                    path = item.filename.replace("\\", "/")
                    if path.startswith("/") or ".." in path.split("/"):
                        raise ValueError("Unsafe ZIP path")

                    if item.file_size > 100 * 1024 * 1024:
                        raise ValueError("File too large")

                archive.extractall(WORKSPACE)

            subprocess.run(
                ["git", "add", "-A"],
                cwd=WORKSPACE,
                check=True
            )

            result = subprocess.run(
                ["git", "commit", "-m", "Upload and extract ZIP"],
                cwd=WORKSPACE,
                capture_output=True,
                text=True
            )

            if result.returncode != 0:
                raise RuntimeError(result.stderr or result.stdout)

            subprocess.run(
                ["git", "push"],
                cwd=WORKSPACE,
                check=True,
                capture_output=True,
                text=True
            )

            message = "ZIP extracted successfully and pushed to GitHub!"

            self.send_response(200)

        except Exception as error:
            message = "Error: " + str(error)
            self.send_response(400)

        self.send_header("Content-Type", "text/plain")
        self.end_headers()
        self.wfile.write(message.encode())

HTTPServer(("0.0.0.0", 8000), UploadHandler).serve_forever()
