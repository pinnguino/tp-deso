import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Capit@l Humano | Gestión de evaluaciones",
  description: "Plataforma de gestión de perfiles, competencias y evaluaciones de candidatos.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="es">
      <body>{children}</body>
    </html>
  );
}
