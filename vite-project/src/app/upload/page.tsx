import { BoletoUpload } from "@/components/dashboard/boleto-upload";

export default function UploadPage() {
  return (
    <div className="px-4 py-6 lg:px-8 lg:py-8 pt-16 lg:pt-8">
      {/* Header */}
      <div className="mb-8">
        <h1 className="text-2xl font-semibold text-foreground">
          Upload de Boletos
        </h1>
        <p className="text-muted-foreground mt-1">
          Faça upload do seu boleto em PDF e deixe a IA extrair os dados automaticamente
        </p>
      </div>

      {/* Upload component */}
      <BoletoUpload />
    </div>
  );
}
