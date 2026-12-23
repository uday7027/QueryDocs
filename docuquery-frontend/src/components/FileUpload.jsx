
// import { useRef, useState } from "react";
// import { uploadDocument } from "../services/api";

// function FileUpload() {
//     const fileInputRef = useRef(null);

//     const [selectedFile, setSelectedFile] = useState(null);
//     const [uploading, setUploading] = useState(false);
//     const [message, setMessage] = useState("");
//     const [error, setError] = useState("");

//     const handleFileChange = (event) => {
//         const file = event.target.files[0];

//         setMessage("");
//         setError("");

//         if (!file) return;

//         if (file.type !== "application/pdf") {
//             setError("Please select a PDF file.");
//             setSelectedFile(null);
//             return;
//         }

//         setSelectedFile(file);
//     };

//     const handleUpload = async () => {
//         if (!selectedFile) {
//             setError("Please select a PDF first.");
//             return;
//         }

//         try {
//             setUploading(true);
//             setError("");
//             setMessage("");

//             const response = await uploadDocument(selectedFile);

//             setMessage(
//                 response.data?.message || "Document uploaded successfully!"
//             );

//             setSelectedFile(null);
//             fileInputRef.current.value = "";
//         } catch (err) {
//             setError(
//                 err.response?.data?.message ||
//                 "Document upload failed. Please try again."
//             );
//         } finally {
//             setUploading(false);
//         }
//     };

//     return (
//         <div className="file-upload">
//             <input
//                 ref={fileInputRef}
//                 type="file"
//                 accept=".pdf,application/pdf"
//                 onChange={handleFileChange}
//             />

//             {selectedFile && (
//                 <p className="selected-file">
//                     Selected: {selectedFile.name}
//                 </p>
//             )}

//             <button
//                 onClick={handleUpload}
//                 disabled={!selectedFile || uploading}
//             >
//                 {uploading ? "Uploading..." : "Upload PDF"}
//             </button>

//             {message && <p className="success-message">{message}</p>}
//             {error && <p className="error-message">{error}</p>}
//         </div>
//     );
// }

// export default FileUpload;
