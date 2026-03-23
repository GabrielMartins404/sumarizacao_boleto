"use client";

import React from "react"

import { useState, useCallback } from "react";
import {
  Upload,
  FileText,
  Sparkles,
  CheckCircle2,
  Shield,
  Cpu,
  X,
  Loader2,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { cn } from "@/lib/utils";

type ProcessingState = "idle" | "uploading" | "processing" | "completed";

interface ExtractedData {
  linhaDigitavel: string;
  valor: string;
  dataVencimento: string;
  beneficiario: string;
}

const mockExtractedData: ExtractedData = {
  linhaDigitavel: "23793.38128 60000.000003 00000.000400 1 84340000012345",
  valor: "123,45",
  dataVencimento: "15/02/2026",
  beneficiario: "Empresa de Energia S.A.",
};

export function BoletoUpload() {
  const [isDragging, setIsDragging] = useState(false);
  const [uploadedFile, setUploadedFile] = useState<File | null>(null);
  const [processingState, setProcessingState] = useState<ProcessingState>("idle");
  const [extractedData, setExtractedData] = useState<ExtractedData | null>(null);

  const handleDragOver = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  }, []);

  const handleDragLeave = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
  }, []);

  const handleDrop = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
    const files = e.dataTransfer.files;
    if (files.length > 0 && files[0].type === "application/pdf") {
      setUploadedFile(files[0]);
      setProcessingState("idle");
      setExtractedData(null);
    }
  }, []);

  const handleFileSelect = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (files && files.length > 0) {
      setUploadedFile(files[0]);
      setProcessingState("idle");
      setExtractedData(null);
    }
  }, []);

  const handleProcessWithAI = useCallback(() => {
    if (!uploadedFile) return;

    setProcessingState("uploading");

    setTimeout(() => {
      setProcessingState("processing");
      setTimeout(() => {
        setProcessingState("completed");
        setExtractedData(mockExtractedData);
      }, 2000);
    }, 1000);
  }, [uploadedFile]);

  const handleClearFile = useCallback(() => {
    setUploadedFile(null);
    setProcessingState("idle");
    setExtractedData(null);
  }, []);

  const handleConfirmAndSave = useCallback(() => {
    alert("Boleto salvo com sucesso!");
    handleClearFile();
  }, [handleClearFile]);

  return (
    <div className="flex flex-col lg:flex-row gap-6">
      {/* Left side - Upload area */}
      <div className="flex-1">
        <Card className="border-border/50 shadow-sm">
          <CardHeader className="pb-4">
            <CardTitle className="text-lg font-semibold text-foreground flex items-center gap-2">
              <Upload className="h-5 w-5 text-primary" />
              Upload de Boleto
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-6">
            {/* Trust badges */}
            <div className="flex flex-wrap items-center gap-4 text-xs text-muted-foreground">
              <div className="flex items-center gap-1.5">
                <Shield className="h-4 w-4 text-success" />
                <span>Criptografia SSL</span>
              </div>
              <div className="flex items-center gap-1.5">
                <Cpu className="h-4 w-4 text-primary" />
                <span>Processamento com IA</span>
              </div>
              <div className="flex items-center gap-1.5">
                <CheckCircle2 className="h-4 w-4 text-success" />
                <span>LGPD Compliant</span>
              </div>
            </div>

            {/* Drop zone */}
            <div
              onDragOver={handleDragOver}
              onDragLeave={handleDragLeave}
              onDrop={handleDrop}
              className={cn(
                "relative flex flex-col items-center justify-center rounded-xl border-2 border-dashed p-12 transition-all duration-200",
                isDragging
                  ? "border-primary bg-primary/5 scale-[1.02]"
                  : "border-border hover:border-primary/50 hover:bg-muted/30",
                uploadedFile && "border-success bg-success/5"
              )}
            >
              {uploadedFile ? (
                <div className="flex flex-col items-center text-center">
                  <div className="flex items-center justify-center w-16 h-16 rounded-xl bg-success/10 mb-4">
                    <FileText className="h-8 w-8 text-success" />
                  </div>
                  <p className="font-medium text-foreground mb-1">{uploadedFile.name}</p>
                  <p className="text-sm text-muted-foreground mb-4">
                    {(uploadedFile.size / 1024).toFixed(1)} KB
                  </p>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={handleClearFile}
                    className="text-muted-foreground hover:text-destructive"
                  >
                    <X className="h-4 w-4 mr-1" />
                    Remover arquivo
                  </Button>
                </div>
              ) : (
                <>
                  <div className="flex items-center justify-center w-16 h-16 rounded-xl bg-primary/10 mb-4">
                    <Upload className="h-8 w-8 text-primary" />
                  </div>
                  <p className="font-medium text-foreground mb-1">
                    Arraste seu boleto aqui
                  </p>
                  <p className="text-sm text-muted-foreground mb-4">
                    ou clique para selecionar
                  </p>
                  <p className="text-xs text-muted-foreground/70">
                    Apenas arquivos PDF (max. 10MB)
                  </p>
                  <input
                    type="file"
                    accept="application/pdf"
                    onChange={handleFileSelect}
                    className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
                  />
                </>
              )}
            </div>

            {/* Process button */}
            <Button
              onClick={handleProcessWithAI}
              disabled={!uploadedFile || processingState !== "idle"}
              className="w-full h-12 bg-primary hover:bg-primary/90 text-primary-foreground font-medium"
            >
              {processingState === "uploading" && (
                <>
                  <Loader2 className="h-5 w-5 mr-2 animate-spin" />
                  Enviando arquivo...
                </>
              )}
              {processingState === "processing" && (
                <>
                  <Loader2 className="h-5 w-5 mr-2 animate-spin" />
                  Processando com IA...
                </>
              )}
              {processingState === "completed" && (
                <>
                  <CheckCircle2 className="h-5 w-5 mr-2" />
                  Processamento concluído
                </>
              )}
              {processingState === "idle" && (
                <>
                  <Sparkles className="h-5 w-5 mr-2" />
                  Processar com IA
                </>
              )}
            </Button>
          </CardContent>
        </Card>
      </div>

      {/* Right side - Extraction results */}
      <div className="lg:w-[400px]">
        <Card
          className={cn(
            "border-border/50 shadow-sm transition-all duration-300",
            extractedData ? "opacity-100" : "opacity-50"
          )}
        >
          <CardHeader className="pb-4">
            <CardTitle className="text-lg font-semibold text-foreground flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-primary" />
              Dados Extraídos pela IA
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            {extractedData ? (
              <>
                <div className="space-y-3">
                  <div className="space-y-1.5">
                    <Label className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                      Linha Digitável
                    </Label>
                    <Input
                      value={extractedData.linhaDigitavel}
                      readOnly
                      className="font-mono text-sm bg-muted/50 border-border"
                    />
                  </div>

                  <div className="grid grid-cols-2 gap-3">
                    <div className="space-y-1.5">
                      <Label className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                        Valor
                      </Label>
                      <Input
                        value={`R$ ${extractedData.valor}`}
                        readOnly
                        className="font-semibold bg-muted/50 border-border"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <Label className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                        Vencimento
                      </Label>
                      <Input
                        value={extractedData.dataVencimento}
                        readOnly
                        className="bg-muted/50 border-border"
                      />
                    </div>
                  </div>

                  <div className="space-y-1.5">
                    <Label className="text-xs font-medium text-muted-foreground uppercase tracking-wide">
                      Beneficiário
                    </Label>
                    <Input
                      value={extractedData.beneficiario}
                      readOnly
                      className="bg-muted/50 border-border"
                    />
                  </div>
                </div>

                {/* Confidence indicator */}
                <div className="flex items-center gap-2 p-3 rounded-lg bg-success/10 border border-success/20">
                  <CheckCircle2 className="h-4 w-4 text-success" />
                  <span className="text-sm text-success font-medium">
                    Confiança da extração: 98%
                  </span>
                </div>

                {/* Confirm button */}
                <Button
                  onClick={handleConfirmAndSave}
                  className="w-full h-12 bg-success hover:bg-success/90 text-success-foreground font-medium"
                >
                  <CheckCircle2 className="h-5 w-5 mr-2" />
                  Confirmar e Salvar
                </Button>
              </>
            ) : (
              <div className="flex flex-col items-center justify-center py-12 text-center">
                <div className="flex items-center justify-center w-14 h-14 rounded-xl bg-muted mb-4">
                  <FileText className="h-7 w-7 text-muted-foreground" />
                </div>
                <p className="text-sm text-muted-foreground">
                  Faça upload de um boleto e<br />
                  processe com IA para ver os dados extraídos
                </p>
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
