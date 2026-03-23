import { Outlet } from "react-router-dom";
import { Sidebar } from "@/components/dashboard/sidebar";

export function DashboardLayout() {
    return (
        <div className="min-h-screen bg-background">
            <Sidebar />
            <main className="lg:pl-64">
                <Outlet />
            </main>
        </div>
    );
}
