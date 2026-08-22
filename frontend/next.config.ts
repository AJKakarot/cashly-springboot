import type { NextConfig } from 'next';

const nextConfig: NextConfig = {
  // Allow opening dev app via LAN IP (e.g. http://192.168.29.90:3000)
  allowedDevOrigins: ['192.168.29.90'],
  images: {
    remotePatterns: [
      { protocol: 'https', hostname: 'lh3.googleusercontent.com' },
      { protocol: 'https', hostname: 'res.cloudinary.com' },
    ],
  },
};

export default nextConfig;
