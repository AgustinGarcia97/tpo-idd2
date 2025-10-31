export async function uploadToCloudinary(file: File): Promise<{ secure_url: string; original_filename?: string }>{
  const cloud = import.meta.env.VITE_CLOUDINARY_CLOUD_NAME as string;
  const preset = import.meta.env.VITE_CLOUDINARY_UPLOAD_PRESET as string;
  if (!cloud || !preset) throw new Error('Cloudinary no configurado. Definí VITE_CLOUDINARY_CLOUD_NAME y VITE_CLOUDINARY_UPLOAD_PRESET');
  const fd = new FormData();
  fd.append('file', file);
  fd.append('upload_preset', preset);
  // usar resource_type auto para soportar imágenes y PDFs
  const res = await fetch(`https://api.cloudinary.com/v1_1/${cloud}/auto/upload`, { method: 'POST', body: fd });
  if (!res.ok) {
    const txt = await res.text();
    try {
      const err = JSON.parse(txt);
      throw new Error(`Cloudinary: ${err?.error?.message || txt}`);
    } catch {
      throw new Error(`Cloudinary: ${txt}`);
    }
  }
  return await res.json();
}


