import { useRef, useState } from "react";
import axios from "axios";
import "./App.css";

const API_URL = "https://document-summary-backend.onrender.com";

function App() {
  const [activeTab, setActiveTab] = useState("file");
  const [selectedFile, setSelectedFile] = useState(null);
  const [text, setText] = useState("");
  const [length, setLength] = useState("medium");

  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const fileInputRef = useRef(null);

  const allowedTypes = [
    "application/pdf",
    "image/png",
    "image/jpeg",
    "image/jpg",
    "image/bmp",
    "image/tiff",
  ];

  const handleFileChange = (event) => {
    const file = event.target.files[0];

    if (!file) {
      return;
    }

    if (!allowedTypes.includes(file.type)) {
      setError(
        "Unsupported file type. Please upload a PDF or image file."
      );
      setSelectedFile(null);
      return;
    }

    if (file.size > 20 * 1024 * 1024) {
      setError("File size must be less than 20 MB.");
      setSelectedFile(null);
      return;
    }

    setSelectedFile(file);
    setError("");
    setResult(null);
  };

  const handleDrop = (event) => {
    event.preventDefault();

    const file = event.dataTransfer.files[0];

    if (!file) {
      return;
    }

    if (!allowedTypes.includes(file.type)) {
      setError(
        "Unsupported file type. Please upload a PDF or image file."
      );
      return;
    }

    if (file.size > 20 * 1024 * 1024) {
      setError("File size must be less than 20 MB.");
      return;
    }

    setSelectedFile(file);
    setError("");
    setResult(null);
  };

  const handleDragOver = (event) => {
    event.preventDefault();
  };

  const generateFileSummary = async () => {
    if (!selectedFile) {
      setError("Please select a PDF or image file.");
      return;
    }

    setLoading(true);
    setError("");
    setResult(null);

    try {
      const formData = new FormData();

      formData.append("file", selectedFile);
      formData.append("length", length);

      const response = await axios.post(
        `${API_URL}/upload`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );

      setResult(response.data);
    } catch (err) {
      console.error(err);

      const message =
        err.response?.data?.error ||
        "Unable to generate summary. Please try again.";

      setError(message);
    } finally {
      setLoading(false);
    }
  };

  const generateTextSummary = async () => {
    if (!text.trim()) {
      setError("Please enter some text.");
      return;
    }

    setLoading(true);
    setError("");
    setResult(null);

    try {
      const response = await axios.post(
        `${API_URL}/text`,
        {
          text: text,
          length: length,
        },
        {
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      setResult(response.data);
    } catch (err) {
      console.error(err);

      const message =
        err.response?.data?.error ||
        "Unable to generate summary. Please try again.";

      setError(message);
    } finally {
      setLoading(false);
    }
  };

  const generateSummary = () => {
    if (activeTab === "file") {
      generateFileSummary();
    } else {
      generateTextSummary();
    }
  };

  const removeFile = () => {
    setSelectedFile(null);
    setResult(null);
    setError("");

    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const getFileIcon = () => {
    if (!selectedFile) {
      return "📄";
    }

    if (selectedFile.type === "application/pdf") {
      return "📕";
    }

    return "🖼️";
  };

  return (
    <div className="app">

      {/* Header */}
      <header className="header">
        <div className="header-content">
          <div className="logo">
            <div className="logo-icon">✦</div>

            <div>
              <h1>Document Summary Assistant</h1>
              <p>Transform documents into intelligent summaries</p>
            </div>
          </div>
        </div>
      </header>

      {/* Main */}
      <main className="container">

        <section className="hero">
          <h2>Understand your documents faster</h2>

          <p>
            Upload a PDF or image, or paste text directly.
            Our AI extracts the important information and
            creates a clear summary.
          </p>
        </section>

        {/* Input Card */}
        <section className="card">

          {/* Tabs */}
          <div className="tabs">

            <button
              className={
                activeTab === "file"
                  ? "tab active"
                  : "tab"
              }
              onClick={() => {
                setActiveTab("file");
                setError("");
              }}
            >
              📄 Upload Document
            </button>

            <button
              className={
                activeTab === "text"
                  ? "tab active"
                  : "tab"
              }
              onClick={() => {
                setActiveTab("text");
                setError("");
              }}
            >
              📝 Enter Text
            </button>

          </div>

          {/* File Upload */}
          {activeTab === "file" && (
            <div className="upload-section">

              <div
                className="drop-zone"
                onDrop={handleDrop}
                onDragOver={handleDragOver}
                onClick={() => fileInputRef.current?.click()}
              >

                <input
                  ref={fileInputRef}
                  type="file"
                  accept=".pdf,.png,.jpg,.jpeg,.bmp,.tiff"
                  onChange={handleFileChange}
                  hidden
                />

                {!selectedFile ? (
                  <>
                    <div className="upload-icon">☁️</div>

                    <h3>
                      Drag & drop your document here
                    </h3>

                    <p>
                      or click to browse from your computer
                    </p>

                    <span className="file-types">
                      PDF, PNG, JPG, JPEG, BMP, TIFF • Max 20 MB
                    </span>
                  </>
                ) : (
                  <div className="selected-file">

                    <div className="file-icon">
                      {getFileIcon()}
                    </div>

                    <div className="file-details">
                      <strong>
                        {selectedFile.name}
                      </strong>

                      <span>
                        {(
                          selectedFile.size /
                          (1024 * 1024)
                        ).toFixed(2)}{" "}
                        MB
                      </span>
                    </div>

                    <button
                      className="remove-button"
                      onClick={(event) => {
                        event.stopPropagation();
                        removeFile();
                      }}
                    >
                      ✕
                    </button>

                  </div>
                )}

              </div>

              <div className="supported-info">
                <span>✓ PDF text extraction</span>
                <span>✓ Image OCR</span>
                <span>✓ AI summarization</span>
              </div>

            </div>
          )}

          {/* Text Input */}
          {activeTab === "text" && (
            <div className="text-section">

              <label htmlFor="documentText">
                Document Text
              </label>

              <textarea
                id="documentText"
                value={text}
                onChange={(event) => {
                  setText(event.target.value);
                  setError("");
                  setResult(null);
                }}
                placeholder="Paste or type your document text here..."
                rows="12"
              />

              <div className="character-count">
                {text.length.toLocaleString()} characters
              </div>

            </div>
          )}

          {/* Summary Options */}
          <div className="options">

            <div className="option-group">

              <label>
                Summary Length
              </label>

              <div className="length-options">

                <button
                  className={
                    length === "short"
                      ? "length-button selected"
                      : "length-button"
                  }
                  onClick={() => setLength("short")}
                >
                  <strong>Short</strong>
                  <span>Quick overview</span>
                </button>

                <button
                  className={
                    length === "medium"
                      ? "length-button selected"
                      : "length-button"
                  }
                  onClick={() => setLength("medium")}
                >
                  <strong>Medium</strong>
                  <span>Balanced summary</span>
                </button>

                <button
                  className={
                    length === "long"
                      ? "length-button selected"
                      : "length-button"
                  }
                  onClick={() => setLength("long")}
                >
                  <strong>Long</strong>
                  <span>Detailed summary</span>
                </button>

              </div>

            </div>

          </div>

          {/* Error */}
          {error && (
            <div className="error-message">
              <span>⚠️</span>
              <span>{error}</span>
            </div>
          )}

          {/* Generate Button */}
          <button
            className="generate-button"
            onClick={generateSummary}
            disabled={loading}
          >

            {loading ? (
              <>
                <span className="spinner"></span>
                Analyzing document...
              </>
            ) : (
              <>
                ✨ Generate Summary
              </>
            )}

          </button>

        </section>

        {/* Loading */}
        {loading && (
          <section className="loading-card">

            <div className="loading-animation">
              <div className="loading-dot"></div>
              <div className="loading-dot"></div>
              <div className="loading-dot"></div>
            </div>

            <h3>Creating your summary</h3>

            <p>
              Extracting content and analyzing the
              important information...
            </p>

          </section>
        )}

        {/* Results */}
        {result && !loading && (
          <section className="results">

            <div className="results-header">
              <div>
                <span className="result-label">
                  AI GENERATED
                </span>

                <h2>Your Document Summary</h2>
              </div>

              <div className="summary-badge">
                {length.charAt(0).toUpperCase() +
                  length.slice(1)}
              </div>
            </div>

            {/* Summary */}
            <div className="result-card summary-card">

              <h3>
                <span>📌</span>
                Summary
              </h3>

              <p className="summary-text">
                {result.summary}
              </p>

            </div>

            {/* Key Points */}
            <div className="result-card">

              <h3>
                <span>💡</span>
                Key Points
              </h3>

              {result.keyPoints &&
              result.keyPoints.length > 0 ? (
                <ul className="key-points">

                  {result.keyPoints.map(
                    (point, index) => (
                      <li key={index}>
                        <span className="check">
                          ✓
                        </span>

                        <span>{point}</span>
                      </li>
                    )
                  )}

                </ul>
              ) : (
                <p>No key points were generated.</p>
              )}

            </div>

            {/* Suggestions */}
            <div className="result-card">

              <h3>
                <span>🚀</span>
                Improvement Suggestions
              </h3>

              <p className="suggestions">
                {result.suggestions ||
                  "No improvement suggestions were generated."}
              </p>

            </div>

            {/* Extracted Text */}
            <details className="extracted-text">

              <summary>
                View Extracted Text
              </summary>

              <div className="extracted-content">
                {result.extractedText}
              </div>

            </details>

          </section>
        )}

      </main>

      {/* Footer */}
      <footer>
        <p>
          Document Summary Assistant • Powered by
          Spring Boot & Gemini AI
        </p>
      </footer>

    </div>
  );
}

export default App;
