package es.iesagora.proyecto_intermodular.view;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.autofill.AutofillManager;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import java.util.Map;

import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.data.SupabaseService;
import es.iesagora.proyecto_intermodular.data.UserRequest;
import es.iesagora.proyecto_intermodular.databinding.FragmentLoginBinding;
import es.iesagora.proyecto_intermodular.network.RetrofitClient;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private SupabaseService supabaseService;
    private CocheViewModel viewModel;
    private GoogleSignInClient mGoogleSignInClient;

    private static final int RC_SIGN_IN = 9001;
    private final String API_KEY = "sb_publishable_hIMzT4GDlAxqpU2HygTPyQ_GJYKqF5U";
    private final String BASE_URL = "https://nftqutenizehjsiiisvs.supabase.co/";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        supabaseService = RetrofitClient.getClient(BASE_URL).create(SupabaseService.class);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken("1090133901818-qvhdjhlfhtbo43p8725pksphf6396ju6.apps.googleusercontent.com")
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        binding.btnLogin.setOnClickListener(v -> ejecutarLoginTradicional());
        binding.btnRegister.setOnClickListener(v -> NavHostFragment.findNavController(this).navigate(R.id.action_login_to_registro));

        if (binding.btnGoogleLogin != null) {
            binding.btnGoogleLogin.setOnClickListener(v -> {
                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                startActivityForResult(signInIntent, RC_SIGN_IN);
            });
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    viewModel.loginDirectoGoogle(account.getEmail(), () -> {
                        notificarExitoAutofill();
                        Toast.makeText(getContext(), "Acceso con Google: " + account.getEmail(), Toast.LENGTH_SHORT).show();
                        NavHostFragment.findNavController(this).navigate(R.id.inicioFragment);
                    });
                }
            } catch (ApiException e) {
                Log.e("GoogleAuth", "Error: " + e.getStatusCode());
                Toast.makeText(getContext(), "Error al conectar con Google", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void ejecutarLoginTradicional() {
        String userInput = binding.etUsuario.getText().toString().trim();
        String pass = binding.etPassword.getText().toString().trim();

        if (userInput.isEmpty() || pass.isEmpty()) {
            Toast.makeText(getContext(), "Rellene todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        String emailFinal = userInput.equalsIgnoreCase("admin") ? "admin@gmail.com" : userInput;
        UserRequest loginRequest = new UserRequest(emailFinal, pass);

        supabaseService.loginUsuario("password", API_KEY, loginRequest).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, @NonNull Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        Map<String, Object> body = response.body();
                        String token = body.get("access_token").toString();
                        Map<String, Object> user = (Map<String, Object>) body.get("user");
                        String uid = user.get("id").toString();

                        notificarExitoAutofill();

                        viewModel.verificarRolYEntrar(uid, token, () -> {
                            NavHostFragment.findNavController(LoginFragment.this).navigate(R.id.inicioFragment);
                        });
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error al procesar datos de acceso", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void notificarExitoAutofill() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AutofillManager afm = requireContext().getSystemService(AutofillManager.class);
            if (afm != null) {
                afm.commit();
            }
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}