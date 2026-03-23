import { Header } from "@/components/dashboard/header";
import { BoletosManagement } from "@/components/dashboard/boletos-management";
import { FileText } from "lucide-react";

export default function BoletosPage() {
  return (
    <div className="min-h-screen bg-background">
      <div className="pt-16 lg:pt-0">
        <Header />
        <div className="p-4 lg:p-8">
          {/* Page Title */}
          <div className="mb-8">
            <div className="flex items-center gap-3 mb-2">
              <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                <FileText className="h-5 w-5 text-primary" />
              </div>
              <div>
                <h1 className="text-2xl font-bold text-foreground">
                  Meus Boletos
                </h1>
                <p className="text-sm text-muted-foreground">
                  Gerencie todos os seus boletos em um só lugar
                </p>
              </div>
            </div>
          </div>

          {/* Boletos Management */}
          <BoletosManagement />
        </div>
      </div>
    </div>
  );
}
