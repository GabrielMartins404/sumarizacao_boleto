import { Button } from "@/components/ui/button";
import { Plus, Bell } from "lucide-react";

export function Header() {
  return (
    <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 className="text-2xl font-bold text-foreground">Dashboard</h1>
        <p className="text-sm text-muted-foreground mt-1">
          Gerencie seus boletos e acompanhe seus pagamentos
        </p>
      </div>
      <div className="flex items-center gap-3">
        <Button
          variant="outline"
          size="icon"
          className="border-border/50 text-muted-foreground hover:text-foreground bg-transparent"
        >
          <Bell className="h-4 w-4" />
        </Button>
        <Button className="bg-primary text-primary-foreground hover:bg-primary/90 shadow-sm">
          <Plus className="h-4 w-4 mr-2" />
          Novo Boleto
        </Button>
      </div>
    </div>
  );
}
