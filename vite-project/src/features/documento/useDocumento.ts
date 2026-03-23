import { useMutation, useQueryClient } from "@tanstack/react-query"
import { enviarDocumento } from "@/features/documento/documento";

export function useDocumentoData() {
    const queryClient = useQueryClient()

    const query = useMutation({
        mutationFn: enviarDocumento,
        onSuccess: () => {
            queryClient.invalidateQueries({
                queryKey: ['documento']
            })
        }
    })

    return {
        ...query,
        data: query.data?.data
    }
}